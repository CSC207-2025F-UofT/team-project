package use_case.logged_in;

public interface TutorLoggedInInputBoundary {
    void switchToSearchView();
    void switchToLoggedOutView();
    void switchToSavedTutorsView();
    void switchToEditProfileView();
}
