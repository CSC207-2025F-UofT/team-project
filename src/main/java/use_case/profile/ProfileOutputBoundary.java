package use_case.profile;

/**
 * Defines the output boundary for profile management results.
 */
public interface ProfileOutputBoundary {

  void prepareProfileView(ProfileOutputData outputData);

  void prepareSuccessView(ProfileOutputData outputData);

  void prepareFailView(String error);

  void prepareLogoutView();
}
