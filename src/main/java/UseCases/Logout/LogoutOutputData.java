package UseCases.Logout;

import BoundaryData.OutputData;

public class LogoutOutputData extends OutputData{

    private final String username;

    public LogoutOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
