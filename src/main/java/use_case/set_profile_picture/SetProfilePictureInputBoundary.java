package use_case.set_profile_picture;

/** Entry point of the Set Profile Picture use case. */
public interface SetProfilePictureInputBoundary {
  /** Sets the logged-in user's picture; the result goes to the output boundary. */
  void execute(SetProfilePictureInputData inputData);
}
