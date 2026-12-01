package game;

public class GameManager {

    // 设置背景坐标、角色初始位置、重力和跳跃次数
    // 배경 좌표, 캐릭터 초기 위치, 중력 및 점프 횟수 설정

    private int bgX = 0;
    private Dog dog = new Dog();
    private boolean gameOver = false;
    private Coin coin = new Coin();
    private Obstacle obstacle = new Obstacle();
    private int score = 0;

    // 跳跃
    // 점프
    public void jump() {
        dog.jump();
    }

    // 每一帧更新游戏状态
    // 매 프레임마다 게임 상태 업데이트
    public void update() {

        // 更新角色
        // 캐릭터 업데이트
        dog.update();

        // 更新背景位置
        // 배경 위치 업데이트
        bgX -= 4;

        if (bgX <= -900) {
            bgX += 900;
        }

        // 更新障碍物
        // 장애물 업데이트
        obstacle.update();

        // 更新金币
        // 코인 업데이트
        coin.update();

        // 判断是否获得金币
        // 코인 획득 여부 확인
        if (coin.getX() + 60 > 100 && coin.getX() < 180 && dog.getY() < 150) {
            score += 10;
            coin.reset();
        }

        // 判断游戏是否结束
        // 게임 종료 여부 확인
        if (obstacle.getX() + 90 > 220 && obstacle.getX() < 230 && dog.getY() > 140) {
            gameOver = true;
        }
    }

    // 获取角色的 Y 坐标
    // 캐릭터의 Y 좌표 가져오기
    public int getDogY() {
        return dog.getY();
    }

    // 获取背景的 X 坐标
    // 배경의 X 좌표 가져오기
    public int getBgX() {
        return bgX;
    }

    // 获取障碍物的 X 坐标
    // 장애물의 X 좌표 가져오기
    public int getObstacleX() {
        return obstacle.getX();
    }

    // 获取游戏结束状态
    // 게임 종료 상태 가져오기
    public boolean isGameOver() {
        return gameOver;
    }

    // 获取金币的 X 坐标
    // 코인의 X 좌표 가져오기
    public int getCoinX() {
        return coin.getX();
    }

    // 获取金币的 Y 坐标
    // 코인의 Y 좌표 가져오기
    public int getCoinY() {
        return coin.getY();
    }

    // 获取当前分数
    // 현재 점수 가져오기
    public int getScore() {
        return score;
    }

}