package use_case.finish_round;

/**
 * the output data for the finish round use case
 */
public class FinishRoundOutputData {
    // username, points, current win streak,
    private final String username;
    private final int pointsChange;
    private final int totalPoints;
    private final boolean won;
    private final int currentStreak;
    private final boolean saved;
    private final String correctAnswer;
    private final String landmark;

    public FinishRoundOutputData(
            String username,
            int pointsChange,
            int totalPoints,
            boolean won,
            int currentStreak,
            boolean saved,
            String correctAnswer,
            String landmark
    ) {
        this.username = username;
        this.pointsChange = pointsChange;
        this.totalPoints = totalPoints;
        this.won = won;
        this.currentStreak = currentStreak;
        this.saved = saved;
        this.correctAnswer = correctAnswer;
        this.landmark = landmark;
    }

    public String getUsername() { return username; }

    public int getPointsChange() { return pointsChange; }

    public int getTotalPoints() { return totalPoints; }

    public boolean isWon() { return won; }

    public int getStreak() { return currentStreak; }

    public boolean isSaved() { return saved; }

    public String getCorrectAnswer() { return correctAnswer; }

    public String getLandmark() { return landmark; }
}
