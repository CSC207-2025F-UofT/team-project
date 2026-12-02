package use_case.logged_in;

public class TutorLoggedInInteractor implements TutorLoggedInInputBoundary {
    private final TutorLoggedInOutputBoundary presenter;

    public TutorLoggedInInteractor(TutorLoggedInOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void switchToSearchView() {

    }

    @Override
    public void switchToLoggedOutView() {

    }

    @Override
    public void switchToSavedTutorsView() {

    }

    @Override
    public void switchToEditProfileView() {presenter.switchToEditProfileView();}
}