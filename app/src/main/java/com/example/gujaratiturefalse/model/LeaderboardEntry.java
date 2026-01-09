package com.example.gujaratiturefalse.model;

public class LeaderboardEntry {

    private String name;
    private long score;
    private String uid;

    // New fields for Result Screen
    private int hearts;
    private String timeTaken;
    private String category;
    private long totalQuestions;
    private java.util.List<java.util.Map<String, Object>> history;

    // Local-only fields (NOT stored in Firestore)
    private int rank;
    private boolean isCurrentUser;

    // Required for Firestore
    public LeaderboardEntry() {
    }

    public LeaderboardEntry(String name, long score, String uid, int hearts, String timeTaken, String category,
            long totalQuestions) {
        this.name = name;
        this.score = score;
        this.uid = uid;
        this.hearts = hearts;
        this.timeTaken = timeTaken;
        this.category = category;
        this.totalQuestions = totalQuestions;
    }

    public String getName() {
        return name;
    }

    public long getScore() {
        return score;
    }

    public String getUid() {
        return uid;
    }

    public int getHearts() {
        return hearts;
    }

    public String getTimeTaken() {
        return timeTaken;
    }

    public String getCategory() {
        return category;
    }

    public long getTotalQuestions() {
        return totalQuestions;
    }

    public void setHearts(int hearts) {
        this.hearts = hearts;
    }

    public void setTimeTaken(String timeTaken) {
        this.timeTaken = timeTaken;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setTotalQuestions(long totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public java.util.List<java.util.Map<String, Object>> getHistory() {
        return history;
    }

    public void setHistory(java.util.List<java.util.Map<String, Object>> history) {
        this.history = history;
    }

    // -------- LOCAL ONLY --------
    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public boolean isCurrentUser() {
        return isCurrentUser;
    }

    public void setCurrentUser(boolean currentUser) {
        isCurrentUser = currentUser;
    }
}
