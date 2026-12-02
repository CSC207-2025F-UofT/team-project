package use_case.Signup;

/**
 * Contains the information returned after successful signup
 */
public class SignupOutputData {
    private final String username;

    /**
     * Creates signup output data for a newly registered username
     *
     * @param username the username of the newly registered account
     */
    public SignupOutputData(String username){
        this.username = username;
    }
    /**
     * Returns the username of the registered account
     *
     * @return the registered username
     */
    public String getUsername(){
        return username;
    }
}
