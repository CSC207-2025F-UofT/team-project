package use_case.sign_up;

import entity.user.User;
import java.util.Locale;
import java.util.UUID;

/**
 * Handles user registration, input validation and account creation.
 */
public class SignUpInteractor implements SignUpInputBoundary {
  private final SignUpAccessInterface userDatabase;
  private final SignUpOutputBoundary presenter;
  private final PasswordHasher passwordHasher;
  private final LocationValidator locationValidator;

  /**
   * Constructs the sign up interactor.
   *
   * @param userDatabase the user data access interface
   * @param presenter the sign up output boundary
   * @param passwordHasher the password hashing service
   * @param locationValidator the location validation service
   */
  public SignUpInteractor(SignUpAccessInterface userDatabase,
                          SignUpOutputBoundary presenter,
                          PasswordHasher passwordHasher,
                          LocationValidator locationValidator) {
    this.userDatabase = userDatabase;
    this.presenter = presenter;
    this.passwordHasher = passwordHasher;
    this.locationValidator = locationValidator;
  }

  @Override
  public void execute(SignUpInputData inputData) {
    String username = inputData.getUsername();
    final String password = inputData.getPassword();
    final String confirmPassword = inputData.getConfirmPassword();
    String name = inputData.getName();
    String zipCode = inputData.getZipCode();
    String countryCode = inputData.getCountryCode();

    if (username == null || username.isBlank()) {
      presenter.prepareFailView("Username is required.");
      return;
    }

    if (!locationValidator.isValidCode(zipCode, countryCode)) {
      presenter.prepareFailView("Invalid postal code or country code");
      return;
    }
    if (name == null || name.isBlank()) {
      presenter.prepareFailView("Name is required.");
      return;
    }
    if (password == null || password.length() < 6 || password.length() > 12) {
      presenter.prepareFailView("Password must be between 6 and 12 character long.");
      return;
    }

    if (!password.equals(confirmPassword)) {
      presenter.prepareFailView("Password does not match.");
      return;
    }

    if (zipCode == null
            || zipCode.isBlank()
            || zipCode.codePoints().anyMatch(c -> Character.isWhitespace(c)
            || Character.isSpaceChar(c))) {
      presenter.prepareFailView("Zip Code is required and cannot have spaces.");
      return;
    }
    if (countryCode == null
        || !countryCode.matches("[a-zA-Z]{2}")) {
      presenter.prepareFailView(
          "Country code must contain exactly two letters.");
      return;
    }
    username = username.strip();
    name = name.strip();
    zipCode = zipCode.toUpperCase(Locale.ROOT);
    countryCode = countryCode.toUpperCase(Locale.ROOT);

    if (userDatabase.existByUserName(username)) {
      presenter.prepareFailView("The username is already taken.");
      return;
    }

    String userId = UUID.randomUUID().toString();
    String passwordHash = passwordHasher.hash(password);

    User user = new User(
        userId,
        username,
        passwordHash,
        name,
        zipCode,
        countryCode
    );

    try {
      userDatabase.save(user);
    } catch (IllegalStateException e) {
      presenter.prepareFailView("Unable to create account. Please try again.");
      return;
    }

    SignUpOutputData outputData = new SignUpOutputData(userId, username);

    presenter.prepareSuccessView(outputData);
  }


}
