package game;

public class Obstacle {

    private int x = 900;
    private int speed = 6;

    // 每一帧更新障碍物的位置
    // 매 프레임마다 장애물 위치 업데이트
    public void update() {

        // 障碍物向左移动
        // 장애물이 왼쪽으로 이동
        x -= speed;

        // 障碍物移动到屏幕左侧之外时，重新设置初始位置
        // 장애물이 화면 왼쪽 밖으로 이동하면 초기 위치로 재설정
        if (x < -50) {
            x = 900;
        }

    }

    // 获取障碍物的 X 坐标
    // 장애물의 X 좌표 가져오기
    public int getX() {
        return x;
    }

}