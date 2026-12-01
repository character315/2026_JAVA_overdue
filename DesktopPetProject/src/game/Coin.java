package game;

public class Coin {

    private int x = 1300;
    private int y = 130;
    private int speed = 5;

    // 每一帧更新金币位置
    // 매 프레임마다 코인 위치 업데이트
    public void update() {

        x -= speed;

        // 金币移动到屏幕左侧之外时，重新设置初始位置
        // 코인이 화면 왼쪽 밖으로 이동하면 초기 위치로 재설정
        if (x < -50) {
            x = 1300;
        }

    }

    // 重置金币位置
    // 코인 위치 초기화
    public void reset() {
        x = 1300;
    }

    // 获取金币的 X 坐标
    // 코인의 X 좌표 가져오기
    public int getX() {
        return x;
    }

    // 获取金币的 Y 坐标
    // 코인의 Y 좌표 가져오기
    public int getY() {
        return y;
    }

}