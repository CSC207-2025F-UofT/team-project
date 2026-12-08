package use_case.reset_password;

public class ResetPasswordInputData {
    String password;
    String confirmPassword;

    public ResetPasswordInputData(String password, String confirmPassword) {
        this.password = password;
        this.confirmPassword = confirmPassword;
    }

    public String getPassword() {
        return password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }
}
