package uses.signup;

import entity.User;
import entity.UserFactory;
import uses.session.UserSession;

import java.util.regex.Pattern;

/**
 * Interactor for the sign-up use case, which validates a new account, saves it and logs the user
 * in.
 */
public class SignupInteractor implements SignupInputBoundary {

    /** Letters, digits, '_' and '-' only, so the username can be used directly as a stored id. */
    private static final Pattern VALID_USERNAME = Pattern.compile("[A-Za-z0-9_-]{1,20}");

    private final SignupDataAccessInterface userRepository;
    private final SignupOutputBoundary outputBoundary;
    private final UserFactory userFactory;
    private final UserSession session;

    public SignupInteractor(SignupDataAccessInterface userRepository,
                            SignupOutputBoundary outputBoundary,
                            UserFactory userFactory, UserSession session) {
        this.userRepository = userRepository;
        this.outputBoundary = outputBoundary;
        this.userFactory = userFactory;
        this.session = session;
    }

    @Override
    public void execute(SignupInputData inputData) {
        if (inputData.getUsername() == null || inputData.getUsername().isBlank()) {
            outputBoundary.prepareFailView("Username cannot be empty.");
            return;
        }
        if (!VALID_USERNAME.matcher(inputData.getUsername()).matches()) {
            outputBoundary.prepareFailView(
                    "Username can only use letters, numbers, _ and -, up to 20 characters.");
            return;
        }
        if (inputData.getPassword() == null || inputData.getPassword().length() < 3) {
            outputBoundary.prepareFailView("Password must be at least 3 characters.");
            return;
        }
        if (!inputData.getPassword().equals(inputData.getRepeatPassword())) {
            outputBoundary.prepareFailView("Passwords must match.");
            return;
        }
        User newUser;
        try {
            if (userRepository.existsByName(inputData.getUsername())) {
                outputBoundary.prepareFailView("Username taken.");
                return;
            }
            newUser = userFactory.register(
                    inputData.getUsername(), inputData.getPassword());
            userRepository.save(newUser);
        } catch (RuntimeException exception) {
            outputBoundary.prepareFailView("Could not sign up. Please try again.");
            return;
        }

        // Signing up goes straight to the main screen, so the new user is logged in.
        session.logIn(newUser);
        SignupOutputData outputData = new SignupOutputData(newUser.getUsername());

        outputBoundary.prepareSuccessView(outputData);
    }
}
