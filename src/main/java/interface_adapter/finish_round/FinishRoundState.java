package interface_adapter.finish_round;

/**
 * State for the Finish Round View Model
 */
public class FinishRoundState {
    private String username = "";
    private boolean won;
    private int pointsChange;
    private int totalPoints;
    private int currentStreak;
    private String saveWarning;
    private String correctAnswer = "";
    private String landmark = "";

    public String getUsername() { return username; }
    public void setUsername(String value) { username = value; }

    public boolean isWon() { return won; }
    public void setWon(boolean value) { won = value; }

    public int getPointsChange() { return pointsChange; }
    public void setPointsChange(int value) { pointsChange = value; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int value) { totalPoints = value; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int value) { currentStreak = value; }

    public String getSaveWarning() { return saveWarning; }
    public void setSaveWarning(String value) { saveWarning = value; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String value) { correctAnswer = value; }

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }
}
