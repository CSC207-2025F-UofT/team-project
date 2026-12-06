package interface_adapter.logged_in;

/**
 * The State information representing the logged-in user.
 */
public class LoggedInState {

    private String username = "";
    private SelectedBody selectedBody;

    public LoggedInState(LoggedInState copy) {
        username = copy.username;
        selectedBody = copy.selectedBody;
    }

    // Because of the previous copy constructor, the default constructor must be explicit.
    public LoggedInState() {

    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public SelectedBody getSelectedBody() {
        return selectedBody;
    }

    public void setSelectedBody(SelectedBody selectedBody) {
        this.selectedBody = selectedBody;
    }

    public String getSelectedObjectId() {
        if (selectedBody == null) {
            return "";
        }
        return selectedBody.id();
    }

    public String getSelectedObjectName() {
        if (selectedBody == null) {
            return "";
        }
        return selectedBody.nameOrDesignation();
    }
}
