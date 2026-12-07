package use_case.login;

public class LoginOutputData {
    String message;
    public LoginOutputData(String message){
        this.message = message;
    }
    public String getMessage() {
        return message;
    }
}
