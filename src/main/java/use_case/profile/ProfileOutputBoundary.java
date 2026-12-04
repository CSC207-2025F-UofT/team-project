package use_case.profile;

public interface ProfileOutputBoundary {

    void prepareProfileView(ProfileOutputData outputData);
    void prepareSuccessView(ProfileOutputData outputData);
    void prepareFailView(String error);
    void prepareLogoutView();
}
