package use_case.Signup;

/**
 * Contains the information submitted for a new account registration
 */
public class SignupInputData {
    private final String username;
    private final String password;
    private final String repeatPassword;

    /**
     * Creates signup input data with a username and two password entries
     *
     * @param username the requested account username
     * @param password the chosen password
     * @param repeatPassword the repeated password used for confirmation
     */
    public SignupInputData(String username, String password, String repeatPassword){
        this.username = username;
        this.password = password;
        this.repeatPassword = repeatPassword;
    }

    /**
     * Returns the requested username
     *
     * @return the requested username
     */
    public String getUsername(){
        return username;
    }
    /**
     * Returns the chosen password
     *
     * @return the chosen password
     */
    public String getPassword(){
        return password;
    }
    /**
     * Returns the repeated password
     *
     * @return the confirmation password
     */
    public String getRepeatPassword(){
        return repeatPassword;
    }
}
