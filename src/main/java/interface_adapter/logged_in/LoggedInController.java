package interface_adapter.logged_in;

import use_case.logged_in.LoggedInInputBoundary;

public class LoggedInController {

    private final LoggedInInputBoundary interactor;

    public LoggedInController(LoggedInInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void switchToProfileCreationView() {
        interactor.switchToProfileCreationView();
    }

    public void switchToEditProfileView() {
        interactor.switchToEditProfileView();
    }
}