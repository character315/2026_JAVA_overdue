package Pomodoro;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * 뽀모도로 타이머 (집중 → 휴식 → 종료)
 * 모든 상태 변경과 이벤트 전달은 EDT 에서 처리한다.
 * 이벤트를 받으려면 TimerListener 를 구현해서 addTimerListener 로 등록한다.
 */
public class PomodoroTimer {

    /** 타이머 상태 */
    public enum State { IDLE, FOCUS, BREAK, PAUSED }

    // ===== 1. 상태 =====
    public static final int DEFAULT_FOCUS_MINUTES = 25;
    public static final int DEFAULT_BREAK_MINUTES = 5;
    public static final int MAX_MINUTES = 180;            // 사용자 입력 상한

    private static final Logger LOG = Logger.getLogger(PomodoroTimer.class.getName());

    private static int focusSeconds = DEFAULT_FOCUS_MINUTES * 60;
    private static int breakSeconds = DEFAULT_BREAK_MINUTES * 60;
    private static int seconds = focusSeconds;            // 남은 시간
    private static boolean running, paused, resting;      // 실행 중 / 일시정지 / 휴식 중

    private static final Timer timer = new Timer(1000, e -> tick());
    private static final List<TimerListener> listeners = new CopyOnWriteArrayList<>();
    private static boolean initStarted;

    // ===== 2. 리스너 등록 =====
    /** 리스너 등록. 등록 즉시 현재 상태와 남은 시간이 그 리스너에게 전달된다. */
    public static void addTimerListener(TimerListener l) {
        runOnEdt(() -> {
            if (l == null || listeners.contains(l)) return;
            listeners.add(l);
            call(l, x -> {
                x.onStateChanged(getState());
                x.onTimeChanged(seconds);
            });
        });
    }

    public static void removeTimerListener(TimerListener l) {
        runOnEdt(() -> listeners.remove(l));
    }

    // ===== 3. 현재 값 조회 (EDT 에서 호출) =====
    public static State getState() {
        if (paused) return State.PAUSED;
        if (!running) return State.IDLE;
        return resting ? State.BREAK : State.FOCUS;
    }

    public static int getRemainingSeconds() { return seconds; }
    public static int getFocusMinutes() { return focusSeconds / 60; }
    public static int getBreakMinutes() { return breakSeconds / 60; }

    // ===== 4. 외부에서 호출하는 기능 =====
    /** DB 준비 + 저장된 설정 불러오기 (타이머 동작과는 무관하며, 실패해도 타이머는 사용 가능) */
    public static void initializeTimer() {
        runOnEdt(() -> {
            if (initStarted) return;
            initStarted = true;
            new Thread(() -> {                             // 파일 I/O 이므로 EDT 밖에서 실행
                if (!DatabaseManager.initializeDatabase()) {
                    showAlert("데이터베이스를 초기화하지 못했습니다. 집중 기록은 저장되지 않습니다.");
                    return;
                }
                int f = DatabaseManager.getIntSetting(DatabaseManager.KEY_FOCUS_MINUTES, DEFAULT_FOCUS_MINUTES);
                int b = DatabaseManager.getIntSetting(DatabaseManager.KEY_BREAK_MINUTES, DEFAULT_BREAK_MINUTES);
                SwingUtilities.invokeLater(() -> applyDurations(f, b));
            }, "db-init").start();
        });
    }

    /** 시간 설정 변경 후 DB 에 저장. 실행 및 일시정지 중에는 변경 불가 (EDT 에서 호출) */
    public static boolean setDurations(int focusMinutes, int breakMinutes) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("EDT에서 호출해야 합니다.");
        }
        if (!applyDurations(focusMinutes, breakMinutes)) return false;
        saveSettingsInBackground(focusMinutes, breakMinutes);
        return true;
    }

    public static void startTimer() {
        runOnEdt(() -> {
            if (running || paused) return;
            initializeTimer();
            running = true;
            timer.start();
            fireState();
        });
    }

    public static void pauseTimer() {
        runOnEdt(() -> {
            if (!running) return;
            timer.stop();
            running = false;
            paused = true;
            fireState();
        });
    }

    public static void resumeTimer() {
        runOnEdt(() -> {
            if (!paused) return;
            paused = false;
            running = true;
            timer.start();
            fireState();
        });
    }

    public static void resetTimer() {
        runOnEdt(() -> {
            timer.stop();
            running = paused = resting = false;
            seconds = focusSeconds;
            fireState();
            fireTime();
        });
    }

    public static void shutdownTimer() {
        runOnEdt(() -> {
            resetTimer();
            listeners.clear();
        });
    }

    // ===== 5. 내부 로직 =====
    /** 1초마다 호출: 시간 감소, 집중 종료 시 휴식으로 전환, 휴식 종료 시 초기화 */
    private static void tick() {
        if (!running) return;

        seconds--;
        if (seconds > 0) {
            fireTime();
            return;
        }

        if (!resting) {                                   // 집중 종료 → 휴식 시작
            saveCompletedFocusSession();
            resting = true;
            seconds = breakSeconds;
            timer.restart();
            fireState();
            fireTime();
            fire(TimerListener::onFocusFinished);
            showAlert("집중 시간이 종료되었습니다!");
        } else {                                          // 휴식 종료 → 초기 상태
            resetTimer();
            fire(TimerListener::onBreakFinished);
            showAlert("휴식 시간이 종료되었습니다!");
        }
    }

    /** 값 검증 후 적용 (DB 저장은 하지 않음) */
    private static boolean applyDurations(int focusMinutes, int breakMinutes) {
        if (running || paused
                || focusMinutes <= 0 || focusMinutes > MAX_MINUTES
                || breakMinutes <= 0 || breakMinutes > MAX_MINUTES) {
            return false;
        }
        focusSeconds = focusMinutes * 60;
        breakSeconds = breakMinutes * 60;
        seconds = focusSeconds;
        fireTime();
        return true;
    }

    /** 완료된 집중 기록을 별도 스레드에서 저장 */
    private static void saveCompletedFocusSession() {
        int duration = focusSeconds;
        new Thread(() -> {
            if (!DatabaseManager.saveFocusSession(duration)) {
                showAlert("집중 기록을 저장하지 못했습니다.");
                 System.out.println("집중 횟수: " + DatabaseManager.getFocusCount());
            }
        }, "focus-record-save").start();
    }

    private static void saveSettingsInBackground(int focusMinutes, int breakMinutes) {
        new Thread(() -> {
            DatabaseManager.saveSetting(DatabaseManager.KEY_FOCUS_MINUTES, focusMinutes);
            DatabaseManager.saveSetting(DatabaseManager.KEY_BREAK_MINUTES, breakMinutes);
        }, "settings-save").start();
    }

    // ===== 6. 이벤트 전달 / 알림 =====
    private static void fireState() {
        State s = getState();
        fire(l -> l.onStateChanged(s));
    }

    private static void fireTime() {
        int s = seconds;
        fire(l -> l.onTimeChanged(s));
    }

    private static void fire(Consumer<TimerListener> action) {
        for (TimerListener l : listeners) call(l, action);
    }

    /** 한 리스너에서 오류가 나도 타이머와 다른 리스너는 계속 동작하도록 보호 */
    private static void call(TimerListener l, Consumer<TimerListener> action) {
        try {
            action.accept(l);
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "TimerListener 처리 오류", e);
        }
    }

    private static void showAlert(String msg) {
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                null, msg, "뽀모도로 타이머", JOptionPane.INFORMATION_MESSAGE));
    }

    private static void runOnEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) action.run();
        else SwingUtilities.invokeLater(action);
    }
}
