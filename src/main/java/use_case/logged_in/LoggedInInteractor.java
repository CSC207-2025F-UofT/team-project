package use_case.logged_in;

public class LoggedInInteractor implements LoggedInInputBoundary {
    private final LoggedInOutputBoundary presenter;

    public LoggedInInteractor(LoggedInOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void switchToProfileCreationView() {
        presenter.switchToProfileCreationView();
    }
    public void switchToEditProfileView() {
        presenter.switchToEditProfileView();
    }
}