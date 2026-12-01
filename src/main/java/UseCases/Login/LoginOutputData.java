package UseCases.Login;

import BoundaryData.OutputData;

public class LoginOutputData extends OutputData{

    private final String username;

    public LoginOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

}
