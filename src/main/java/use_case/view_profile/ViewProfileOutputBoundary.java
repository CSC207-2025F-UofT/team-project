package use_case.view_profile;

/** Receives the user's profile. */
public interface ViewProfileOutputBoundary {
  /** Shows the user's profile. */
  void prepareSuccessView(ViewProfileOutputData outputData);

  /** Shows why the profile could not be shown. */
  void prepareFailView(String errorMessage);
}
