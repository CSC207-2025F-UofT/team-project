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
}