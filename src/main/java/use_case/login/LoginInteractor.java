package use_case.login;

import entity.User;
import use_case.AccountStorageException;
import use_case.PasswordService;

/** Checks credentials and starts an in-memory session. */
public class LoginInteractor implements LoginInputBoundary {
    private final LoginUserDataAccessInterface users;
    private final LoginOutputBoundary presenter;
    private final PasswordService passwords;

    public LoginInteractor(LoginUserDataAccessInterface users, LoginOutputBoundary presenter,
                           PasswordService passwords) {
        this.users = users;
        this.presenter = presenter;
        this.passwords = passwords;
    }

    @Override
    public void execute(LoginInputData input) {
        String username = input.getUsername() == null ? "" : input.getUsername().trim();
        String password = input.getPassword();
        // A rejected login must never leave a previous session authenticated.
        users.setCurrentUsername(null);
        if (username.isEmpty() || password == null || password.isEmpty()) {
            presenter.prepareFailView("Enter your username and password.");
            return;
        }
        try {
            User user = users.get(username);
            if (user == null || !passwords.matches(password, user.getPasswordHash())) {
                presenter.prepareFailView("The username or password is incorrect.");
                return;
            }
            users.setCurrentUsername(user.getName());
            presenter.prepareSuccessView(new LoginOutputData(user.getName()));
        }
        catch (AccountStorageException exception) {
            presenter.prepareFailView("Accounts could not be loaded. Please try again.");
        }
    }
}
