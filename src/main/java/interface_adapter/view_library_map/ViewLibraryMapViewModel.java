package interface_adapter.view_library_map;

import entity.LibraryLocation;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class ViewLibraryMapViewModel {

    public static final String VIEW_NAME = "library map";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private LibraryLocation matchedLocation;
    private List<LibraryLocation> allLocations = List.of();
    private String error;

    public LibraryLocation getMatchedLocation() {
        return matchedLocation;
    }

    public void setMatchedLocation(
            LibraryLocation matchedLocation) {
        this.matchedLocation = matchedLocation;
    }

    public List<LibraryLocation> getAllLocations() {
        return allLocations;
    }

    public void setAllLocations(
            List<LibraryLocation> allLocations) {
        this.allLocations = List.copyOf(allLocations);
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
