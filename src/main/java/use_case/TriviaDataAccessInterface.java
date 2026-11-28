package use_case;

import entity.Trivia;
import entity.TriviaSpec;

/** Provides a question without exposing HTTP or JSON details. */
public interface TriviaDataAccessInterface {

    /**
     * Returns one question.
     *
     * @throws DataAccessException if the question cannot be retrieved
     */
    Trivia fetchQuestion(TriviaSpec spec);
}