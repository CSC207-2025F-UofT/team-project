package use_case.signup;

import entity.UserFactory;
import use_case.AccountStorageException;
import use_case.PasswordService;

/** Account creation, adapted from the course signup example. */
public class SignupInteractor implements SignupInputBoundary {
    private static final String NAME_TAKEN = "That username is already taken.";
    private final SignupUserDataAccessInterface users;
    private final SignupOutputBoundary presenter;
    private final UserFactory factory;
    private final PasswordService passwords;

    public SignupInteractor(SignupUserDataAccessInterface users, SignupOutputBoundary presenter,
                            UserFactory factory, PasswordService passwords) {
        this.users = users;
        this.presenter = presenter;
        this.factory = factory;
        this.passwords = passwords;
    }

    @Override
    public void execute(SignupInputData input) {
        String username = input.getUsername() == null ? "" : input.getUsername().trim();
        String password = input.getPassword();
        if (!username.matches("[A-Za-z0-9_.-]{1,32}")) {
            presenter.prepareFailView("Use 1–32 letters, numbers, dots, underscores or hyphens for your username.");
        }
        else if (password == null || password.length() < 8 || password.length() > 128) {
            presenter.prepareFailView("Use a password of 8–128 characters.");
        }
        else if (!password.equals(input.getRepeatPassword())) {
            presenter.prepareFailView("The two passwords do not match.");
        }
        else {
            try {
                if (users.existsByName(username)) {
                    presenter.prepareFailView(NAME_TAKEN);
                    return;
                }
                users.save(factory.create(username, passwords.hash(password)));
                presenter.prepareSuccessView(new SignupOutputData(username));
            }
            catch (DuplicateUsernameException exception) {
                presenter.prepareFailView(NAME_TAKEN);
            }
            catch (AccountStorageException exception) {
                presenter.prepareFailView("The account could not be saved. Check the account storage and try again.");
            }
        }
    }

    @Override
    public void switchToLoginView() { presenter.switchToLoginView(); }
}
