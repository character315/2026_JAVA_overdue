package Pomodoro;

/** 임시 테스트용 (확인 후 삭제): 타이머 창 + 두 번째 리스너(펫 역할) 이벤트 확인 */
public class TimerCheck {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            PomodoroTimer.addTimerListener(new TimerListener() {   // 펫이 할 일을 흉내 낸 리스너
                public void onTimeChanged(int s) { if (s % 10 == 0) System.out.println("[펫] 남은 시간 " + s); }
                public void onStateChanged(PomodoroTimer.State st) { System.out.println("[펫] 상태 → " + st); }
                public void onFocusFinished() { System.out.println("[펫] 집중 완료!"); }
                public void onBreakFinished() { System.out.println("[펫] 휴식 끝!"); }
            });
            TimerFrame.open();
        });
    }
}