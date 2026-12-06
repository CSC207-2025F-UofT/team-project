package use_case.signup;

import entity.User;
import org.mindrot.jbcrypt.BCrypt;

/** The sign-up rules: validate the input, check the username is free, hash the password, save. */
public class SignupInteractor {
    private final SignupUserDataAccessInterface userDataAccess;

    public SignupInteractor(SignupUserDataAccessInterface userDataAccess) {
        this.userDataAccess = userDataAccess;
    }

    /**
     * Creates a new account.
     * @throws IllegalArgumentException with a user-friendly message if anything is wrong
     */
    public User execute(String username, String password) {
        if (username == null || !username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new IllegalArgumentException("Username must be 3-20 letters, digits or _");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }

        String normalisedUsername = username.toLowerCase();
        if (userDataAccess.existsByUsername(normalisedUsername)) {
            throw new IllegalArgumentException("Username is already taken");
        }

        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = new User(normalisedUsername, passwordHash);
        userDataAccess.save(user);
        return user;
    }
}
