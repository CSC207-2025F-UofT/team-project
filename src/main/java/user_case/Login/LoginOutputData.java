package user_case.Login;

/**
 * Carries the authenticated username to the login presenter
 */
public class LoginOutputData {
    private final String username;

    /**
     * Creates LoginOutputData with the dependencies for its operation
     *
     * @param username the username associated with the account
     */
    public LoginOutputData(String username){
        this.username = username;
    }

    /**
     * Returns the username
     * @return username
     */
    public String getUsername(){
        return username;
    }
}
