package use_case.login;

public class LoginInputData {

    private final String usernameOrEmail;
    private final String password;

    public LoginInputData(String usernameOrEmail, String password) {
        this.usernameOrEmail = usernameOrEmail;
        this.password = password;
    }

    String getUsernameOrEmail() {
        return usernameOrEmail;
    }

    String getPassword() {
        return password;
    }

}