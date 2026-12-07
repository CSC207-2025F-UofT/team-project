package use_case.profile;

/**
 * Defines the input boundary for profile management.
 */
public interface ProfileInputBoundary {

  void loadProfile();

  void execute(ProfileInputData inputData);

  void logout();
}
