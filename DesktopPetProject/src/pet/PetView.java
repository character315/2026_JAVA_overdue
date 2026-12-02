package pet;

import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

// 화면 표시와 메뉴 생성
public class PetView extends JFrame {

    //아이콘
    private final ImageIcon jumpIcon = loadIcon("/img/jump.gif");
    private final ImageIcon danceIcon = loadIcon("/img/music-dance.gif");
    private final ImageIcon sleepIcon = loadIcon("/img/sleepy.gif");
    private final JLabel dogLabel = new JLabel(jumpIcon);

    //메뉴아이템
    private final JMenuItem idleItem = new JMenuItem("기본");
    private final JMenuItem danceItem = new JMenuItem("댄스");
    private final JMenuItem sleepItem = new JMenuItem("휴식");
    private final JMenuItem timerItem = new JMenuItem("뽀모도로 타이머");
    private final JMenuItem gameItem = new JMenuItem("러닝 미니게임");
    private final JMenuItem exitItem = new JMenuItem("종료");

    //창_Petview
    public PetView() {
        setTitle("Desktop Pet");
        setSize(300, 300);
        //창 투명하게...
        setUndecorated(true); 
        setBackground(new Color(0, 0, 0, 0));
        setAlwaysOnTop(true);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        add(dogLabel);

        //메뉴 팝업
        JPopupMenu menu = new JPopupMenu();
        menu.add(idleItem);
        menu.add(danceItem);
        menu.add(sleepItem);
        menu.addSeparator();
        menu.add(timerItem);
        menu.add(gameItem);
        menu.addSeparator();
        menu.add(exitItem);
        dogLabel.setComponentPopupMenu(menu);
    }

    private ImageIcon loadIcon(String path) {
        URL url = getClass().getResource(path);
        if (url == null) {
            throw new IllegalStateException("Missing image: " + path);
        }
        return new ImageIcon(url);
    }

    //애니메이션 상태 변경
    void updateAnimation(PetState state) {
        switch (state) {
            case IDLE:
                dogLabel.setIcon(jumpIcon);
                break;
            case DANCE:
                dogLabel.setIcon(danceIcon);
                break;
            case SLEEP:
                dogLabel.setIcon(sleepIcon);
                break;
            case TEMP_DANCE:
                dogLabel.setIcon(danceIcon);
                break;
        }
    }

    JLabel getDogLabel() {
        return dogLabel;
    }

    //아이템 실현
    void bindTimerAction(Runnable openTimer) {
    timerItem.addActionListener(e -> openTimer.run());
}

    void bindGameAction(Runnable openGame) {
    gameItem.addActionListener(e -> openGame.run());
}

    void bindMenuActions(Runnable idle, Runnable dance,
                         Runnable sleep, Runnable close) {
        idleItem.addActionListener(e -> idle.run());
        danceItem.addActionListener(e -> dance.run());
        sleepItem.addActionListener(e -> sleep.run());
        exitItem.addActionListener(e -> close.run());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                close.run();
            }
        });
    }
}
