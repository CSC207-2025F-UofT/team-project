package use_case.signup;

/**
 * Contains the information submitted during registration.
 */
public class SignupInputData {
    private final String displayName;
    private final String email;
    private final String password;
    private final String repeatPassword;

    /**
     * Creates a registration request.
     *
     * @param displayName the user's display name
     * @param email the user's email address
     * @param password the chosen password
     * @param repeatPassword the password confirmation
     */
    public SignupInputData(String displayName, String email,
                           String password, String repeatPassword) {
        this.displayName = displayName;
        this.email = email;
        this.password = password;
        this.repeatPassword = repeatPassword;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRepeatPassword() {
        return repeatPassword;
    }
}