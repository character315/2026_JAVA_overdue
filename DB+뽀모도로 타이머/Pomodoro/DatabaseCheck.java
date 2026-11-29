package Pomodoro;

/** 임시 테스트용 (확인 후 삭제): DatabaseManager 동작 확인 */
public class DatabaseCheck {
    public static void main(String[] args) {
        System.out.println("초기화: " + DatabaseManager.initializeDatabase());
        System.out.println("집중 저장: " + DatabaseManager.saveFocusSession(1500));
        System.out.println("점수 저장: " + DatabaseManager.saveGameScore(100));
        System.out.println("설정 저장: " + DatabaseManager.saveSetting(DatabaseManager.KEY_FOCUS_MINUTES, 30));
        System.out.println("설정 읽기(30 예상): " + DatabaseManager.getIntSetting(DatabaseManager.KEY_FOCUS_MINUTES, 25));
        System.out.println("집중 횟수: " + DatabaseManager.getFocusCount());
        System.out.println("총 집중 시간(초): " + DatabaseManager.getTotalFocusSeconds());
        for (DatabaseManager.FocusRecord r : DatabaseManager.getFocusHistory(5)) {
            System.out.println("  기록 " + r.getId() + " | " + r.getCompletedAt() + " | " + r.getDurationSeconds() + "초");
        }
        for (DatabaseManager.GameRecord r : DatabaseManager.getGameScores(5)) {
            System.out.println("  점수 " + r.getId() + " | " + r.getScore() + " | " + r.getPlayedAt());
        }
    }
}