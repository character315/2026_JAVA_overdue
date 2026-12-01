package game;

import javax.swing.*;
import java.awt.event.*;

public class GameController {

    private GameManager manager;
    private GamePanel panel;
    private Timer timer;
    private boolean scoreSaved = false; 

    public GameController(GameManager manager, GamePanel panel) {

        this.manager = manager;
        this.panel = panel;

        // 键盘监听
        // 키보드 이벤트 리스너 설정
        panel.setFocusable(true);

        panel.addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    manager.jump();
                }

            }
        });

        // 游戏时间循环
        // 게임 타이머 반복 실행
        timer = new Timer(16, e -> {

            manager.update();

            if (manager.isGameOver()) {
                timer.stop();
             // 게임 점수 저장
                if (!scoreSaved) {
                    int score = manager.getScore();

                    boolean saved = DatabaseManager.saveGameScore(score);

                    if (saved) {
                        scoreSaved = true;
                        System.out.println("성적:" + score);
                    } 
                }
            }

            panel.repaint();

        });
    }

    // 开始游戏
    // 게임 시작
    public void start() {
        if (timer != null && !timer.isRunning()){
            timer.start();
            panel.requestFocusInWindow();
        }
    }

    // 停止游戏
    // 게임 정지
    public void stop() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }
    // 게임 창이 닫힐 때 호출: 타이머 정지 및 리스너 제거
    public void dispose() {
        stop();
        for (ActionListener l : timer.getActionListeners()) {
            timer.removeActionListener(l);
        }
    }
}
