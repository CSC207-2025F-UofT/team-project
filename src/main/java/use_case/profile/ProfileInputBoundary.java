package use_case.profile;

public interface ProfileInputBoundary {

    void loadProfile();
    void execute(ProfileInputData inputData);
    void logout();
}
