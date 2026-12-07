package use_case.browse;

import entity.Attempt;
import entity.Quiz;

import java.util.List;

public interface BrowseDataAccessInterface {
    List<Quiz> loadAllQuizzes();

    List<Attempt> loadAllAttempts();

    /**
     * Removes all saved quizzes from persistent storage.
     */
    void clearAllQuizzes();

    /**
     * Removes all previous attempts from persistent storage.
     */
    void clearAllAttempts();
}