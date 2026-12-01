package use_case.logged_in;

public class StudentLoggedInInteractor implements StudentLoggedInInputBoundary {
    private final StudentLoggedInOutputBoundary presenter;

    public StudentLoggedInInteractor(StudentLoggedInOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void switchToProfileCreationView() {
        presenter.switchToProfileCreationView();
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
}