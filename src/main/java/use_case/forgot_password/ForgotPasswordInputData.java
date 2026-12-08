package use_case.forgot_password;

public class ForgotPasswordInputData {
    String usernameOrEmail;

    public ForgotPasswordInputData(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }

    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }
}
