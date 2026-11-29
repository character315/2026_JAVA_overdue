package Pomodoro;

/**
 * 타이머가 보내는 이벤트 4가지.
 * PomodoroTimer.addTimerListener(listener) 로 등록하고, 모든 이벤트는 EDT 에서 전달된다.
 */
public interface TimerListener {

    /** 남은 시간이 바뀔 때 (실행 중에는 매초, 초기화/시간 설정 변경 시에도 호출) */
    void onTimeChanged(int remainingSeconds);

    /** 상태가 바뀔 때: IDLE(대기) / FOCUS(집중) / BREAK(휴식) / PAUSED(일시정지) */
    void onStateChanged(PomodoroTimer.State state);

    /** 집중 시간이 끝났을 때 (바로 이어서 휴식이 시작됨) */
    void onFocusFinished();

    /** 휴식 시간이 끝났을 때 (바로 이어서 IDLE 상태가 됨) */
    void onBreakFinished();
}