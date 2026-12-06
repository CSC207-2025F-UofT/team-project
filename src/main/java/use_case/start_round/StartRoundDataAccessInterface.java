package use_case.start_round;

import entity.AnswerCity;
import entity.Round;

/**
 * DAO interface for the start round use case
 */
public interface StartRoundDataAccessInterface {
    /**
     * gets the Answer city object for the question
     * @return Answer city object for the question
     */
    AnswerCity getRandomAnswerCity();

    /**
     * saves the round data
     * @param round the Round object to save
     */
    void saveRound(Round round);
}
