package use_case.login;

import entity.User;
import org.mindrot.jbcrypt.BCrypt;

/** The log-in rules: find the user and check the password against the stored hash. */
public class LoginInteractor {
    private static final String WRONG_CREDENTIALS = "Wrong username or password";

    private final LoginUserDataAccessInterface userDataAccess;

    public LoginInteractor(LoginUserDataAccessInterface userDataAccess) {
        this.userDataAccess = userDataAccess;
    }

    /**
     * Logs a user in.
     * @throws IllegalArgumentException if the username or password is wrong
     */
    public User execute(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException(WRONG_CREDENTIALS);
        }
        return userDataAccess.findByUsername(username.toLowerCase())
                .filter(user -> passwordMatches(password, user.passwordHash()))
                .orElseThrow(() -> new IllegalArgumentException(WRONG_CREDENTIALS));
    }

    /**
     * Checks a password against a bcrypt hash.
     * Hashes made by other tools (e.g. Node.js) start with "$2b$" or "$2y$"; jBCrypt only
     * reads "$2a$", but the hash itself is the same, so we just swap the prefix.
     * A broken hash counts as a wrong password instead of crashing.
     */
    private static boolean passwordMatches(String password, String hash) {
        if (hash == null) {
            return false;
        }
        if (hash.startsWith("$2b$") || hash.startsWith("$2y$")) {
            hash = "$2a$" + hash.substring(4);
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
