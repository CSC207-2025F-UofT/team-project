package use_case.forgot_password;

public class ForgotPasswordOutputData {
    private String messsage;

    public ForgotPasswordOutputData(String messsage) {
        this.messsage = messsage;
    }

    public String getMesssage() {
        return messsage;
    }
}
