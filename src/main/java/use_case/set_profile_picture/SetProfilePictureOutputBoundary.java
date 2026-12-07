package use_case.set_profile_picture;

/** Receives the result of setting a profile picture. */
public interface SetProfilePictureOutputBoundary {
  /** Shows the new profile picture. */
  void prepareSuccessView(SetProfilePictureOutputData outputData);

  /** Shows why the profile picture could not be set. */
  void prepareFailView(String errorMessage);
}
