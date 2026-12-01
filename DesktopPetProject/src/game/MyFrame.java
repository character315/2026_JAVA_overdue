package game;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MyFrame extends JFrame {

    private GameManager manager;
    private GamePanel panel;
    private GameController controller;

    // 游戏窗口初始化
    // 게임 창 초기화
    public MyFrame() {

        // 设置窗口标题
        // 창 제목 설정
        setTitle("Running Game");

        // 设置窗口大小
        // 창 크기 설정
        setSize(900, 600);

        // 将窗口显示在屏幕中央
        // 창을 화면 중앙에 배치
        setLocationRelativeTo(null);

        // 设置窗口关闭方式
        // 창 닫기 방식 설정
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建游戏对象
        // 게임 객체 생성
        manager = new GameManager();
        panel = new GamePanel(manager);
        controller = new GameController(manager, panel);

        // 显示游戏画面
        // 게임 화면 표시
        add(panel);
        // 창을 닫을 때 게임 타이머와 음악 정지
        addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosing(WindowEvent e) {
        controller.stop();
        }
    });
        setVisible(true);

        // 启动游戏
        // 게임 시작
        controller.start();

    }
    public static void open() {
    SwingUtilities.invokeLater(() -> new MyFrame());
    }

    // 프로그램 시작점
    public static void main(String[] args) {

        // 在事件分发线程中启动游戏窗口
        // 이벤트 디스패치 스레드에서 게임 창 실행
        SwingUtilities.invokeLater(() -> new MyFrame());

    }

}
