package use_case.signup;

/**
 * Contains the result of successful registration.
 * Passwords and password hashes are not included.
 */
public class SignupOutputData {
    private final String email;

    /**
     * Creates a successful registration result.
     *
     * @param email the registered email address
     */
    public SignupOutputData(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}