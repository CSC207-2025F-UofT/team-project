package interface_adapter.game_running;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The state information representing the current game that is running.
 */
public class GameRunningState {
    private String questionText = "";
    private int answerCount = 0;
    private ArrayList<String> correctPlayerAnswers = new ArrayList<>();
    private ArrayList<Integer> answerPoints = new ArrayList<>();
    private String loadQuestionError = null;
    private String questionInputError = null;
    private String wrongGuessMessage = null;
    private String team1Name = "";
    private String team2Name = "";
    private String activeTeam = "";
    private String guess = "";
    private boolean correct = false;
    private int pointsAwarded = 0;
    private int team1Score = 0;
    private int team2Score = 0;
    private String scoreError = null;

    // Add all the stuff for last guess. Then can the QuestionInputPresenter fill these in????.
    // Game running view can then read them? Decoupled?????

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public int getAnswerCount() {
        return answerCount;
    }

    public void setAnswerCount(int answerCount) {
        this.answerCount = answerCount;
        this.correctPlayerAnswers = new ArrayList<>(Collections.nCopies(answerCount, null));
    }

    public void setAnswerPoints(ArrayList<Integer> answerPoints) {
        this.answerPoints = answerPoints;
    }

    public int getAnswerPoints(int i) {
        return this.answerPoints.get(i);
    }

    public ArrayList<String> getCorrectPlayerAnswers() {
        return correctPlayerAnswers;
    }

    public void setCorrectPlayerAnswer(int index, String answer) {
        this.correctPlayerAnswers.set(index, answer);
    }

    public String getLoadQuestionError() {
        return loadQuestionError;
    }

    public void setLoadQuestionError(String loadQuestionError) {
        this.loadQuestionError = loadQuestionError;
    }

    public String getQuestionInputError() {return questionInputError;}

    public void setQuestionInputError(String questionInputError) {this.questionInputError = questionInputError;}

    public String getWrongGuessMessage() {return wrongGuessMessage;}

    public void setWrongGuessMessage(String wrongGuessMessage) {this.wrongGuessMessage = wrongGuessMessage;}
  
    public String getTeam1Name() { return team1Name; }

    public String getTeam2Name() { return team2Name; }

    public void setTeam1Name(String team1Name) {this.team1Name = team1Name; }

    public void setTeam2Name(String team2Name) {this.team2Name = team2Name; }

    public String getActiveTeam() { return activeTeam; }

    public void setActiveTeam(String activeTeam) { this.activeTeam = activeTeam; }

    public String getGuess() { return guess; }

    public void setGuess(String guess) { this.guess = guess; }

    public boolean isCorrect() { return correct; }

    public void setCorrect(boolean correct) { this.correct = correct; }

    public int getPointsAwarded() { return pointsAwarded; }

    public void setPointsAwarded(int pointsAwarded) { this.pointsAwarded = pointsAwarded; }

    public int getTeam1Score() { return team1Score; }

    public void setTeam1Score(int team1Score) { this.team1Score = team1Score; }

    public int getTeam2Score() { return team2Score; }

    public void setTeam2Score(int team2Score) { this.team2Score = team2Score; }

    public String getScoreError() { return scoreError; }

    public void setScoreError(String scoreError) { this.scoreError = scoreError; }
}
