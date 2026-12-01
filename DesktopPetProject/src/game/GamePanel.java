package game;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JPanel;


public class GamePanel extends JPanel {

    private GameManager manager;
    private Image bg;
    private Image dog;
    private Image obstacle;
    private Image coin;

    // 游戏画面初始化
    // 게임 화면 초기화
    public GamePanel(GameManager manager) {

        this.manager = manager;

        bg = loadImage("/images/bg2.png");
        dog = loadImage("/images/walk_01.gif");
        obstacle = loadImage("/images/grass.png");
        coin = loadImage("/images/coin_01.png");

    }
    
    private Image loadImage(String path) {
        URL url = GamePanel.class.getResource(path);
        if (url == null) {
            throw new IllegalStateException("Missing image: " + path);
        }
        return new ImageIcon(url).getImage();
    }

    // 绘制游戏画面
    // 게임 화면 그리기
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        // 绘制第一张背景图片
        // 첫 번째 배경 이미지 그리기
        g.drawImage(bg, manager.getBgX(), 0, getWidth(), getHeight(), this);

        // 绘制第二张背景图片，实现背景循环滚动
        // 두 번째 배경 이미지를 그려 배경이 반복해서 스크롤되도록 구현
        g.drawImage(bg, manager.getBgX() + getWidth(), 0, getWidth(), getHeight(), this);

        // 绘制角色
        // 캐릭터 그리기
        g.drawImage(dog, 100, manager.getDogY(), this);

        // 绘制障碍物
        // 장애물 그리기
        g.drawImage(obstacle, manager.getObstacleX(), 330, 90, 90, this);

        // 绘制金币
        // 코인 그리기
        g.drawImage(coin, manager.getCoinX(), manager.getCoinY(), 60, 60, this);

        // 设置分数的字体
        // 점수 글꼴 설정
        g.setFont(new Font("Arial", Font.BOLD, 36));

        // 显示当前分数
        // 현재 점수 표시
        g.drawString("Score: " + manager.getScore(), 20, 50);

        // 判断游戏是否结束
        // 게임 종료 여부 확인
        if (manager.isGameOver()) {

            // 设置游戏结束文字的字体
            // 게임 종료 문구의 글꼴 설정
            g.setFont(new Font("Arial", Font.BOLD, 60));

            // 显示游戏结束信息
            // 게임 종료 메시지 표시
            g.drawString("GAME OVER", 300, 250);

            // 设置最终分数的字体
            // 최종 점수의 글꼴 설정
            g.setFont(new Font("Arial", Font.BOLD, 30));

            // 显示最终分数
            // 최종 점수 표시
            g.drawString("Final Score: " + manager.getScore(), 320, 310);
        }
    }
}
