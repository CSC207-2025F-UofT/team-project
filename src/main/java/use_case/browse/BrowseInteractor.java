package use_case.browse;

import entity.Quiz;
import entity.Attempt;

import java.util.List;

public class BrowseInteractor
        implements BrowseInputBoundary {

    private final BrowseDataAccessInterface dataAccess;
    private final BrowseOutputBoundary presenter;

    public BrowseInteractor(
            BrowseDataAccessInterface dataAccess,
            BrowseOutputBoundary presenter) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void refresh() {

        try {
            List<Quiz> quizzes =
                    dataAccess.loadAllQuizzes();

            List<Attempt> attempts =
                    dataAccess.loadAllAttempts();

            BrowseOutputData outputData =
                    new BrowseOutputData(quizzes, attempts);

            presenter.prepareList(outputData);

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load quizzes or attempts."
            );
        }
    }

    /**
     * Clears saved quizzes and refreshes the library.
     * Attempt history is preserved.
     */
    @Override
    public void clearQuizzes() {

        try {
            dataAccess.clearAllQuizzes();

        } catch (RuntimeException e) {
            presenter.prepareClearFailView(
                    "Unable to clear saved quizzes."
            );
            return;
        }

        refresh();
    }

    /**
     * Clears attempt history and refreshes the library.
     * Saved quizzes are preserved.
     */
    @Override
    public void clearHistory() {

        try {
            dataAccess.clearAllAttempts();

        } catch (RuntimeException e) {
            presenter.prepareClearFailView(
                    "Unable to clear attempt history."
            );
            return;
        }

        refresh();
    }
}