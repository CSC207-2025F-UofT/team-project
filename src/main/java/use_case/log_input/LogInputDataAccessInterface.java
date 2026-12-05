package use_case.log_input;

import entity.Board;
import entity.RoundRecord;

/**
 * Data Access Interface for the Log Input Use Case.
 */
public interface LogInputDataAccessInterface {
    RoundRecord getCurrentRoundRecord();

    void setCurrentRoundRecord(RoundRecord roundRecord);

    Board getCurrentBoard();
}
