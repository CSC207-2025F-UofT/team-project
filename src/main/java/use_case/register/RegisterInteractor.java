
package use_case.register;

import entity.User;
import java.io.UncheckedIOException;
import java.util.UUID;

public class RegisterInteractor implements RegisterInputBoundary {

    private final RegisterDataAccessInterface userDataAccess;
    private final RegisterOutputBoundary registerPresenter;
    private final RegisterPasswordHasher passwordHasher;

    public RegisterInteractor(
            RegisterDataAccessInterface userDataAccess,
            RegisterOutputBoundary registerPresenter,
            RegisterPasswordHasher passwordHasher) {

        this.userDataAccess = userDataAccess;
        this.registerPresenter = registerPresenter;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void execute(RegisterInputData inputData) {
        String username = inputData.getUsername();
        String password = inputData.getPassword();
        String repeatPassword = inputData.getRepeatPassword();

        if (username == null || username.trim().isEmpty()) {
            registerPresenter.prepareFailView(
                    "Username is required.");
            return;
        }

        if (password == null || password.length() < 8) {
            registerPresenter.prepareFailView(
                    "Password must contain at least 8 characters.");
            return;
        }

        if (!password.equals(repeatPassword)) {
            registerPresenter.prepareFailView(
                    "Passwords do not match.");
            return;
        }

        if (userDataAccess.existsByName(username)) {
            registerPresenter.prepareFailView(
                    "Username already exists.");
            return;
        }

        String userId = UUID.randomUUID().toString();
        String passwordHash = passwordHasher.hash(password);

        User user = new User(userId, username, passwordHash);

        try {
            userDataAccess.save(user);
        } catch (UncheckedIOException e) {
            registerPresenter.prepareFailView(
                    "Could not save account. Please try again.");
            return;
        }

        registerPresenter.prepareSuccessView(
                new RegisterOutputData(username));
    }
}
