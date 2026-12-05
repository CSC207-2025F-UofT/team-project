package use_case.login;

public class LoginOutputData {

    private final String username;

    LoginOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
