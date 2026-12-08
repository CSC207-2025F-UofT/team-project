package use_case.reset_password;

public class ResetPasswordOutputData {
    String message;

    public ResetPasswordOutputData(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
