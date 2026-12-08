package UseCases.ViewUserData;

import BoundaryData.InputData;

import java.util.Objects;

public class ViewUserDataInputData extends InputData {
    private final String username;

    public ViewUserDataInputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
