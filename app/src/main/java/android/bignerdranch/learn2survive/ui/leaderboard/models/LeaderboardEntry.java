package android.bignerdranch.learn2survive.ui.leaderboard.models;

public class LeaderboardEntry {
    private int rank;
    private String displayName;
    private int level;
    private int xp;
    private int rankingScore;

    public LeaderboardEntry(int rank, String displayName, int level, int xp, int rankingScore) {
        this.rank = rank;
        this.displayName = displayName;
        this.level = level;
        this.xp = xp;
        this.rankingScore = rankingScore;
    }

    public int getRank() {
        return rank;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getLevel() {
        return level;
    }

    public int getXp() {
        return xp;
    }

    public int getRankingScore() {
        return rankingScore;
    }
}
