package interface_adapter.logged_in;

/**
 * The State information representing the logged-in user.
 */
public class LoggedInState {

    private String username = "";
    private String selectedObjectId = "";
    private String selectedObjectName = "";

    public LoggedInState(LoggedInState copy) {
        username = copy.username;
        selectedObjectId = copy.selectedObjectId;
        selectedObjectName = copy.selectedObjectName;
    }

    public LoggedInState() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSelectedObjectId() {
        return selectedObjectId;
    }

    public void setSelectedObjectId(String selectedObjectId) {
        this.selectedObjectId = selectedObjectId;
    }

    public String getSelectedObjectName() {
        return selectedObjectName;
    }

    public void setSelectedObjectName(String selectedObjectName) {
        this.selectedObjectName = selectedObjectName;
    }
}
