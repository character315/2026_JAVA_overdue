package game;

public class Dog {

    // 设置地面 Y 坐标
    // 바닥의 Y 좌표 설정
    private static final int GROUND_Y = 220;

    private int y = GROUND_Y;
    private int velocityY = 0;
    private int jumpCount = 0;

    // 角色跳跃
    // 캐릭터 점프
    public void jump() {

        // 限制最多跳跃两次，实现二段跳
        // 최대 두 번까지 점프할 수 있도록 제한하여 이단 점프 구현
        if (jumpCount < 2) {

            velocityY = -15;
            jumpCount++;

        }
    }

    // 每一帧更新角色的位置
    // 매 프레임마다 캐릭터 위치 업데이트
    public void update() {

        // 根据垂直速度更新 Y 坐标
        // 수직 속도에 따라 Y 좌표 업데이트
        y += velocityY;

        // 重力使垂直速度逐渐增加
        // 중력에 의해 수직 속도가 점차 증가
        velocityY += 1;

        // 判断角色是否到达地面
        // 캐릭터가 바닥에 도달했는지 확인
        if (y >= GROUND_Y) {

            // 将角色固定在地面
            // 캐릭터를 바닥 위치에 고정
            y = GROUND_Y;

            // 重置垂直速度
            // 수직 속도 초기화
            velocityY = 0;

            // 重置跳跃次数
            // 점프 횟수 초기화
            jumpCount = 0;

        }
    }

    // 获取角色的 Y 坐标
    // 캐릭터의 Y 좌표 가져오기
    public int getY() {
        return y;
    }

}