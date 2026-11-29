package user_case.Login;

/**
 * Holds the credentials submitted for Login
 */
public class LoginInputData {
    private final String username;
    private final String password;

    /**
     * Creates LoginInputCata with the dependencies required for its operation
     *
     * @param username the username associated with her account
     * @param password the password supplied by the user
     */
    public LoginInputData(String username, String password){
        this.username = username;
        this.password = password;
    }

    /**
     * Returns the username
     *
     * @return username
     */
    public String getUsername(){
        return username;
    }

    /**
     * Returns the stored password value
     *
     * @return the stored password value
     */
    public String getPassword() {
        return password;
    }
}
