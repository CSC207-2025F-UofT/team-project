package interface_adapter.logged_in;

import use_case.logged_in.StudentLoggedInInputBoundary;

public class StudentLoggedInController {

    private final StudentLoggedInInputBoundary interactor;

    public StudentLoggedInController(StudentLoggedInInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void switchToProfileCreationView() {
        interactor.switchToProfileCreationView();
    }
}