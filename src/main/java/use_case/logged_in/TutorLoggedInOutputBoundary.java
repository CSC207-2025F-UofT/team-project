package use_case.logged_in;

import use_case.profile_creation.ProfileOutputData;

public interface TutorLoggedInOutputBoundary {
    void prepareSuccessView(ProfileOutputData outputData);
    void switchToEditProfileView();
}
