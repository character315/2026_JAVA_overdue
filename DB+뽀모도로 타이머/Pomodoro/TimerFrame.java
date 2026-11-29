package Pomodoro;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * 뽀모도로 타이머 창. 펫 메뉴에서 TimerFrame.open() 한 줄로 열 수 있다.
 * 창은 화면 표시만 담당하고, 계산은 모두 PomodoroTimer 가 한다.
 * 창을 닫아도 타이머는 계속 동작한다.
 */
public class TimerFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static TimerFrame instance;                   // 창은 하나만 열린다

    private final JLabel timeLabel = new JLabel("25:00", SwingConstants.CENTER);
    private final JLabel stateLabel = new JLabel("대기", SwingConstants.CENTER);
    private final JButton startBtn = new JButton("시작");
    private final JButton pauseBtn = new JButton("일시정지");
    private final JButton resumeBtn = new JButton("재개");
    private final JButton resetBtn = new JButton("초기화");

    private final JSpinner focusSpinner = new JSpinner(
            new SpinnerNumberModel(PomodoroTimer.DEFAULT_FOCUS_MINUTES, 1, PomodoroTimer.MAX_MINUTES, 1));
    private final JSpinner breakSpinner = new JSpinner(
            new SpinnerNumberModel(PomodoroTimer.DEFAULT_BREAK_MINUTES, 1, PomodoroTimer.MAX_MINUTES, 1));
    private final JButton applyBtn = new JButton("적용");

    /** 타이머 이벤트를 받아 화면만 갱신한다 */
    private final transient TimerListener listener = new TimerListener() {
        public void onTimeChanged(int remainingSeconds) {
            timeLabel.setText(String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60));
            showSavedDurations();
        }
        public void onStateChanged(PomodoroTimer.State state) {
            updateButtons(state);
            showSavedDurations();
        }
        public void onFocusFinished() { }
        public void onBreakFinished() { }
    };

    // ===== 열기 =====
    public static void open() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(TimerFrame::open);
            return;
        }
        if (instance == null) instance = new TimerFrame();
        instance.setVisible(true);
        instance.toFront();
    }

    // ===== 화면 구성 =====
    private TimerFrame() {
        super("뽀모도로 타이머");

        timeLabel.setFont(timeLabel.getFont().deriveFont(Font.BOLD, 48f));

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(timeLabel);
        top.add(stateLabel);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(startBtn);
        buttons.add(pauseBtn);
        buttons.add(resumeBtn);
        buttons.add(resetBtn);

        JPanel settings = new JPanel(new FlowLayout());
        settings.add(new JLabel("집중(분)"));
        settings.add(focusSpinner);
        settings.add(new JLabel("휴식(분)"));
        settings.add(breakSpinner);
        settings.add(applyBtn);

        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
        add(settings, BorderLayout.SOUTH);
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 버튼 → 타이머 호출
        startBtn.addActionListener(e -> PomodoroTimer.startTimer());
        pauseBtn.addActionListener(e -> PomodoroTimer.pauseTimer());
        resumeBtn.addActionListener(e -> PomodoroTimer.resumeTimer());
        resetBtn.addActionListener(e -> PomodoroTimer.resetTimer());
        applyBtn.addActionListener(e -> applySettings());

        // 창을 닫으면 리스너 해제 (타이머는 계속 동작)
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                PomodoroTimer.removeTimerListener(listener);
                instance = null;
            }
        });

        pack();
        setLocationRelativeTo(null);

        PomodoroTimer.addTimerListener(listener);   // 등록 즉시 현재 상태가 전달된다
        PomodoroTimer.initializeTimer();            // DB 준비 + 저장된 설정 불러오기
    }

    // ===== 화면 갱신 =====
    /** 상태에 따라 버튼 활성화와 상태 문구를 바꾼다 */
    private void updateButtons(PomodoroTimer.State state) {
        boolean idle = state == PomodoroTimer.State.IDLE;
        boolean active = state == PomodoroTimer.State.FOCUS || state == PomodoroTimer.State.BREAK;
        boolean paused = state == PomodoroTimer.State.PAUSED;

        startBtn.setEnabled(idle);
        pauseBtn.setEnabled(active);
        resumeBtn.setEnabled(paused);
        resetBtn.setEnabled(!idle);

        focusSpinner.setEnabled(idle);              // 시간 설정은 대기 상태에서만 변경 가능
        breakSpinner.setEnabled(idle);
        applyBtn.setEnabled(idle);

        if (idle) stateLabel.setText("대기");
        else if (paused) stateLabel.setText("일시정지");
        else stateLabel.setText(state == PomodoroTimer.State.FOCUS ? "집중" : "휴식");
    }

    /** 대기 상태일 때 입력칸에 현재 적용된 시간(DB 에서 불러온 값 포함)을 표시 */
    private void showSavedDurations() {
        if (PomodoroTimer.getState() == PomodoroTimer.State.IDLE) {
            focusSpinner.setValue(PomodoroTimer.getFocusMinutes());
            breakSpinner.setValue(PomodoroTimer.getBreakMinutes());
        }
    }

    private void applySettings() {
        int focus = (Integer) focusSpinner.getValue();
        int rest = (Integer) breakSpinner.getValue();
        if (!PomodoroTimer.setDurations(focus, rest)) {
            JOptionPane.showMessageDialog(this, "지금은 시간을 변경할 수 없습니다.",
                    "뽀모도로 타이머", JOptionPane.WARNING_MESSAGE);
        }
    }
}