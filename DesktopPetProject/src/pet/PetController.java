package pet;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import Pomodoro.TimerFrame;
import Pomodoro.PomodoroTimer;
import Pomodoro.TimerListener;
import game.MyFrame;

public class PetController {
    private final PetModel model;
    private final PetView view;
    private final Timer danceTimer;
    private final Timer idleTimer;
    private boolean closed;


    private final TimerListener timerListener = new TimerListener() {

    @Override
    public void onTimeChanged(int remainingSeconds) {
    }

    @Override
    public void onStateChanged(PomodoroTimer.State state) {
        switch (state) {
            case IDLE:
            case FOCUS:
                showIdle();
                break;

            case BREAK:
                showSleep();
                break;

            case PAUSED:
                break;
        }
    }

    @Override
    public void onFocusFinished() {
    }

    @Override
    public void onBreakFinished() {
    }
};


    

    PetController(PetModel model, PetView view) {
        this.model = model;
        this.view = view;

        danceTimer = new Timer(3000, e -> {
            if (model.getState() == PetState.TEMP_DANCE) {
                showIdle();
            }
        });
        
        danceTimer.setRepeats(false);
        idleTimer = new Timer(60000, e -> {
            if (model.getState() == PetState.IDLE) {
                showSleep();
            }
        });
        idleTimer.setRepeats(false);

        view.bindMenuActions(this::showIdle, this::showDance,
                             this::showSleep, this::close);
        view.bindTimerAction(TimerFrame::open);
        view.bindGameAction(MyFrame::open);

        view.getDogLabel().addMouseListener(new MouseAdapter() {
        	@Override
        	public void mouseClicked(MouseEvent e) {
        	    if (!SwingUtilities.isLeftMouseButton(e)) {
        	        return;
        	    }

        	    if (model.getState() != PetState.DANCE) {
        	        playDance();
        	    }
        	}
            
        });

        PetMovementHandler movement = new PetMovementHandler(view, this::resetIdleTimer);
        view.getDogLabel().addMouseListener(movement);
        view.getDogLabel().addMouseMotionListener(movement);
        showIdle();
        PomodoroTimer.addTimerListener(timerListener);
    }

    private void changeState(PetState state) {
        danceTimer.stop();
        idleTimer.stop();

        model.setState(state);
        view.updateAnimation(state);

        switch (state) {
            case IDLE:
                idleTimer.restart();
                break;

            case TEMP_DANCE:
                danceTimer.restart();
                break;

            case DANCE:
            case SLEEP:
                break;
        }
    }

    private void resetIdleTimer() {
        if (!closed && model.getState() == PetState.IDLE) {
            idleTimer.restart();
        }
    }

    // 모든 명령을 Swing 이벤트 스레드에서 처리한다.
    private void runOnEdt(Runnable task) {
        Runnable action = () -> {
            if (!closed) task.run();
        };
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }

    public void showIdle() {
        runOnEdt(() -> changeState(PetState.IDLE));
    }

    public void showDance() {
        runOnEdt(() -> changeState(PetState.DANCE));
    }

    public void showSleep() {
        runOnEdt(() -> changeState(PetState.SLEEP));
    }

    public void playDance() {
        runOnEdt(() -> changeState(PetState.TEMP_DANCE));
    }

    public void close() {
    runOnEdt(() -> {
        closed = true;
        PomodoroTimer.removeTimerListener(timerListener);
        danceTimer.stop();
        idleTimer.stop();
        view.dispose();
    });
}
}
