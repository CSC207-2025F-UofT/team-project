package interface_adapter.find_matches;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * Holds the information displayed by the Find Matches view.
 */
public class FindMatchesViewModel {

    public static final String VIEW_NAME = "find matches";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private List<String> rows = List.of();
    private String libraryName;
    private String error;

    public List<String> getRows() {
        return rows;
    }

    public void setRows(List<String> rows) {
        this.rows = rows;
    }

    public String getLibraryName() {
        return libraryName;
    }

    public void setLibraryName(String libraryName) {
        this.libraryName = libraryName;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void firePropertyChanged() {
        support.firePropertyChange("state", null, this);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
