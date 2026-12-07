package use_case.browse;

public interface BrowseInputBoundary {
    void refresh();

    /**
     * Clears all saved quizzes.
     */
    void clearQuizzes();

    /**
     * Clears all previous attempts.
     */
    void clearHistory();
}