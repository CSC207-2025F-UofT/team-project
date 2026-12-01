package interface_adapter.TestSelection;

/**
 * The state for the Test Selection View Model.
 */

public class TestSelectionState {

    private String username = "";
    private String testError;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTestError() {
        return testError;
    }

    public void setTestError(String testError) {
        this.testError = testError;
    }
}
