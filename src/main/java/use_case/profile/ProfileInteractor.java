package use_case.profile;

import entity.user.User;
import entity.user.UserSession;
import java.util.Locale;
import use_case.sign_up.LocationValidator;


/**
 * Handles profile retrieval, profile updates and logout.
 */
public class ProfileInteractor implements ProfileInputBoundary {

  private final ProfileAccessInterface userDatabase;
  private final ProfileOutputBoundary presenter;
  private final UserSession userSession;
  private final LocationValidator locationValidator;

  /**
   * Constructs the profile interactor.
   *
   * @param userDatabase the profile data access interface
   * @param presenter the profile output boundary
   * @param userSession the current user session
   * @param locationValidator the location validation service
   */
  public ProfileInteractor(
          ProfileAccessInterface userDatabase,
          ProfileOutputBoundary presenter,
          UserSession userSession,
          LocationValidator locationValidator) {
    this.userDatabase = userDatabase;
    this.presenter = presenter;
    this.userSession = userSession;
    this.locationValidator = locationValidator;

  }

  @Override
  public void loadProfile() {
    if (!userSession.isLoggedIn()) {
      presenter.prepareFailView("Please log in first.");
      return;
    }

    User user = userDatabase.getUser(userSession.getCurrentUsername());

    if (user == null) {
      presenter.prepareFailView("User not found.");
      return;
    }
    presenter.prepareProfileView(createOutputData(user));
  }

  @Override
  public void execute(ProfileInputData inputData) {
    if (!userSession.isLoggedIn()) {
      presenter.prepareFailView("Please log in first.");
      return;
    }

    String name = inputData.getName();
    String zipCode = inputData.getZipCode();
    String countryCode = inputData.getCountryCode();

    if (name == null || name.isBlank()
            || zipCode == null || zipCode.isBlank() || countryCode == null
            || countryCode.isBlank()) {
      presenter.prepareFailView("Please complete all required fields.");

      return;
    }

    if (zipCode.strip().codePoints().anyMatch(
        c -> Character.isWhitespace(c)
            || Character.isSpaceChar(c))) {

      presenter.prepareFailView("Invalid postal code.");
      return;
    }

    if (!countryCode.strip().matches("[a-zA-Z]{2}")) {
      presenter.prepareFailView("Invalid country code.");
      return;
    }
    name = name.strip();
    zipCode = zipCode.strip().toUpperCase(Locale.ROOT);
    countryCode = countryCode.strip().toUpperCase(Locale.ROOT);

    User currentUser = userDatabase.getUser(userSession.getCurrentUsername());

    if (currentUser == null) {
      presenter.prepareFailView("User not found.");
      return;
    }

    if (!locationValidator.isValidCode(zipCode, countryCode)) {
      presenter.prepareFailView("Unable to verify location.");
      return;
    }

    User updateUser = new User(
            currentUser.getId(),
            currentUser.getUsername(),
            currentUser.getPasswordH(),
            name,
            zipCode,
            countryCode);

    try {
      userDatabase.save(updateUser);
    } catch (IllegalStateException e) {
      presenter.prepareFailView("Unable to save profile changes.");
      return;
    }

    presenter.prepareSuccessView(createOutputData(updateUser));
  }

  @Override
  public void logout() {
    userSession.logout();
    presenter.prepareLogoutView();
  }

  private ProfileOutputData createOutputData(User user) {
    return new ProfileOutputData(
            user.getUsername(),
            user.getName(),
            user.getZipCode(),
            user.getCountryCode());
  }

}
