package interface_adapter.open_document;

import entity.User;

/**
 * The state for the Open Document View Model.
 */
public class OpenDocumentState {
    private String name = "";
    private String contents = "";
    private String error;

    public String getName() {
        return name;
    }

    public String getError() { return error; }

    public String getContents() { return contents; }

    public void setName(String name) { this.name = name; }

    public void setContents(String contents) {
        this.contents = contents;
    }

    public void setError(String error) { this.error = error; }

    @Override
    public String toString() {
        return "OpenDocumentState{"
                + "name='" + name + '\''
                + ", contents='" + contents + '\''
                + '}';
    }
}