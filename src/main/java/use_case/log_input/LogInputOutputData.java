package use_case.log_input;

public class LogInputOutputData {
    private final int roundNumber;
    private final String teamName;
    private final String questionText;
    private final String guess;
    private final int pointsAwarded;
    private final boolean correct;
    private final String winningTeam;
    private final String losingTeam;

    public LogInputOutputData(int roundNumber, String teamName, String questionText, String guess, int pointsAwarded, boolean correct, String winningTeam, String losingTeam) {
        this.roundNumber = roundNumber;
        this.teamName = teamName;
        this.questionText = questionText;
        this.guess = guess;
        this.pointsAwarded = pointsAwarded;
        this.correct = correct;
        this.winningTeam = winningTeam;
        this.losingTeam = losingTeam;
    }

    public int getRoundNumber() {
        return roundNumber;
    }
    public String getTeam() {
        return teamName;
    }
    public String getQuestionText() {
        return questionText;
    }
    public String getGuess() {
        return guess;
    }
    public int getPointsAwarded() {
        return pointsAwarded;
    }
    public boolean isCorrect() {
        return correct;
    }
    public String getWinningTeam() {
        return winningTeam;
    }
    public String getLosingTeam() {
        return losingTeam;
    }
}
