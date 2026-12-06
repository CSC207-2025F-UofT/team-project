package use_case.question_input;

import entity.*;

/**
 * Data Access Interface for the Question Input Use Case.
 */
public interface QuestionInputDataAccessInterface {
    /**
     * Gets the board for the game being played.
     * @return the current Board (question, teams and wrong guess count)
     */
    Board getCurrentBoard();

    /**
     * Gets the round currently being played.
     * @return the current RoundRecord, or null if no guess has been logged yet
     */
    RoundRecord getCurrentRound();
}
