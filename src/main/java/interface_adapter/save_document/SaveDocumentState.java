package interface_adapter.save_document;

import entity.User;

/**
 * The state for the Save Document View Model.
 */
public class SaveDocumentState {
    private String name = "";

    public String getName() {
        return name;
    }

    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return "SaveDocumentState{"
                + "name='" + name + '\''
                + '}';
    }
}