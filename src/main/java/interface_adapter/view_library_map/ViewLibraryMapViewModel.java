package interface_adapter.view_library_map;

import use_case.view_library_map.LibraryLocationData;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class ViewLibraryMapViewModel {

    public static final String VIEW_NAME = "library map";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private LibraryLocationData matchedLocation;
    private List<LibraryLocationData> allLocations = List.of();
    private String error;

    public LibraryLocationData getMatchedLocation() {
        return matchedLocation;
    }

    public void setMatchedLocation(
            LibraryLocationData matchedLocation) {
        this.matchedLocation = matchedLocation;
    }

    public List<LibraryLocationData> getAllLocations() {
        return allLocations;
    }

    public void setAllLocations(
            List<LibraryLocationData> allLocations) {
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
