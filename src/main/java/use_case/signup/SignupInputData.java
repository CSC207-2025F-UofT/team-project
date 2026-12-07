package use_case.signup;

/*
Input Data for Signup use case.
 */
public class SignupInputData {
    private String username;
    private String password;
    private String passwordConfirm;

    public SignupInputData(String username, String password, String passwordConfirm){
        this.username = username;
        this.password = password;
        this.passwordConfirm = passwordConfirm;
    }

    String getUsername() {
        return username;
    }

    String getPassword() {
        return password;
    }

    String getPasswordConfirm() {
        return passwordConfirm;
    }

}
