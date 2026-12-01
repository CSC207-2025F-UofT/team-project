package use_case.logged_in;

public interface StudentLoggedInInputBoundary {
    void switchToProfileCreationView();
    void switchToSearchView();
    void switchToLoggedOutView();
    void switchToSavedTutorsView();
}
