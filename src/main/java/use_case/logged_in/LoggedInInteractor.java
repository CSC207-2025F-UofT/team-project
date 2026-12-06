package use_case.logged_in;

/**
 * Interactor for the logged-in screen's navigation.
 */
public class LoggedInInteractor implements LoggedInInputBoundary {
    private final LoggedInOutputBoundary presenter;

    public LoggedInInteractor(LoggedInOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void switchToUserViewGraphView() {
        presenter.switchToUserViewGraphView();
    }

    @Override
    public void switchToTestSelectionView() {
        presenter.switchToTestSelectionView();
    }

    @Override
    public void switchToProductivityInputView() {
        presenter.switchToProductivityInputView();
    }

    @Override
    public void switchToMoodInputView() {
        presenter.switchToMoodInputView();
    }
}
