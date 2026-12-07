package interface_adapter.profile;

import use_case.profile.ProfileInputBoundary;
import use_case.profile.ProfileInputData;

/**
 * Handles user requests related to profile management.
 */
public class ProfileController {

  private final ProfileInputBoundary interactor;

  public ProfileController(ProfileInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void loadProfile() {
    interactor.loadProfile();
  }

  /**
   * Executes a profile update request.
   *
   * @param name the updated name
   * @param zipCode the updated postal code
   * @param countryCode the updated country code
   */
  public void execute(
          String name,
          String zipCode,
          String countryCode) {
    ProfileInputData inputData = new ProfileInputData(name, zipCode, countryCode);

    interactor.execute(inputData);
  }

  public void logout() {
    interactor.logout();
  }

}
