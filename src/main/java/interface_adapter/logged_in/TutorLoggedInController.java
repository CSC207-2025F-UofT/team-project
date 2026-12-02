package interface_adapter.logged_in;

import use_case.logged_in.TutorLoggedInInputBoundary;

public class TutorLoggedInController {

    private final TutorLoggedInInputBoundary interactor;

    public TutorLoggedInController(TutorLoggedInInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void switchToEditProfileView() {interactor.switchToEditProfileView();}
}