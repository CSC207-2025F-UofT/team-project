package use_case.load_question;

import entity.Question;

/**
 * The DataAccessInterface for the LoadQuestion use case
 */
public interface LoadQuestionDataAccessInterface {
    /**
     * @return whether there is an available question that has not yet been used
     */
    boolean existsUnusedQuestion();

    /**
     * @return the next available question
     */
    Question getNextQuestion();
}
