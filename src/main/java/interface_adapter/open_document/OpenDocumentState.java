package interface_adapter.open_document;

import entity.User;

/**
 * The state for the Open Document View Model.
 */
public class OpenDocumentState {
    private String name = "";
    private User accessor = new User("name");
    private String error;

    public String getName() {
        return name;
    }

    public User getAccessor() { return accessor; }

    public String getError() { return error; }

    public void setName(String name) { this.name = name; }

    public void setAccessor(User accessor) { this.accessor = accessor; }

    public void setError(String error) { this.error = error; }

    @Override
    public String toString() {
        return "OpenDocumentState{"
                + "name='" + name + '\''
                + ", accessor='" + accessor.getName() + '\''
                + '}';
    }
}