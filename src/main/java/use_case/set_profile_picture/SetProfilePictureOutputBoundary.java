package use_case.set_profile_picture;

public interface SetProfilePictureOutputBoundary {
    void prepareSuccessView(SetProfilePictureOutputData outputData);
    void prepareFailView(String errorMessage);
}
