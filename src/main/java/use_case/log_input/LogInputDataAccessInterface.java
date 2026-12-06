package use_case.log_input;

import entity.Board;
import entity.RoundRecord;

/**
 * Data Access Interface for the Log Input Use Case.
 */
public interface LogInputDataAccessInterface {
    /**
     * Gets the round currently being played.
     * @return the current RoundRecord, or null if no round has been started yet
     */
    RoundRecord getCurrentRoundRecord();

    /**
     * Sets the round currently being played and saves it to the game's list of rounds.
     * @param roundRecord the new round to start
     */
    void setCurrentRoundRecord(RoundRecord roundRecord);

    Board getCurrentBoard();
}
