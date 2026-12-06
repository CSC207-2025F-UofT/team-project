package use_case.finish_round;

import entity.Player;
import entity.Round;

/**
 * the input data for the finish round use case
 */
public class FinishRoundInputData {
    private final String username;
    private final Round round;
    private final String correctAnswer;

    public FinishRoundInputData(String username, Round round, String correctAnswer){
        this.username = username;
        this.round = round;
        this.correctAnswer = correctAnswer;
    }

    public String getUsername() { return username; }

    public Round getRound() { return round; }

    public String getCorrectAnswer() { return correctAnswer; }
}
