package use_case.signup;

import entity.User;
import use_case.authentication.PasswordHasher;

import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Validates registration details and saves a new account.
 */
public class SignupInteractor implements SignupInputBoundary {
    private final SignupUserDataAccessInterface userDataAccess;
    private final PasswordHasher passwordHasher;
    private final SignupOutputBoundary presenter;

    /**
     * Creates the registration interactor.
     *
     * @param userDataAccess the account storage
     * @param passwordHasher the password hashing service
     * @param presenter the registration result presenter
     */
    public SignupInteractor(
            SignupUserDataAccessInterface userDataAccess,
            PasswordHasher passwordHasher,
            SignupOutputBoundary presenter) {
        this.userDataAccess = Objects.requireNonNull(userDataAccess);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(SignupInputData inputData) {
        if (inputData == null) {
            presenter.prepareFailView("Registration details are required.");
            return;
        }

        String name = inputData.getDisplayName();
        String email = inputData.getEmail();
        String password = inputData.getPassword();
        String confirmation = inputData.getRepeatPassword();

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()
                || confirmation == null || confirmation.isBlank()) {
            presenter.prepareFailView("Please fill in all fields.");
            return;
        }

        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            presenter.prepareFailView("Please enter a valid email address.");
            return;
        }

        if (!password.equals(confirmation)) {
            presenter.prepareFailView("Passwords do not match.");
            return;
        }

        try {
            if (userDataAccess.findByEmail(email) != null) {
                presenter.prepareFailView("This email is already registered.");
                return;
            }

            User user = new User(
                    UUID.randomUUID().toString(),
                    name,
                    email,
                    passwordHasher.hash(password)
            );
            userDataAccess.save(user);
        }
        catch (IllegalArgumentException exception) {
            presenter.prepareFailView(exception.getMessage());
            return;
        }
        catch (UncheckedIOException exception) {
            presenter.prepareFailView(
                    "Could not save your account. Please try again.");
            return;
        }

        presenter.prepareSuccessView(new SignupOutputData(email));
    }
}