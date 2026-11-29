package use_case.edit_quiz;

import entity.Quiz;

/**
 * Where the edit quiz use case reads the quiz from and saves it to.
 */
public interface EditQuizDataAccessInterface {

    Quiz getQuiz();

    /** Replaces the saved quiz with the given one. */
    void saveQuiz(Quiz quiz);
}
