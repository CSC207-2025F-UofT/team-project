package interface_adapter.journal;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

/**
 * Everything the journal screen shows. Shared by the three journal presenters.
 */
public class JournalViewModel {

    private List<String> photoPaths = new ArrayList<>();

    // The tagged place; locationName is null when the entry has no location.
    private String locationName;
    private Double latitude;
    private Double longitude;
    private byte[] mapImage;
    private String locationError = "";

    private String error = "";
    private String successMessage = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public List<String> getPhotoPaths() {
        return new ArrayList<>(photoPaths);
    }

    public void setPhotoPaths(List<String> photoPaths) {
        this.photoPaths = new ArrayList<>(photoPaths);
    }

    public String getLocationName() {
        return locationName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public byte[] getMapImage() {
        return mapImage;
    }

    public void setLocation(
            String name,
            double latitude,
            double longitude,
            byte[] mapImage) {

        this.locationName = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.mapImage = mapImage;
    }

    public void clearLocation() {
        locationName = null;
        latitude = null;
        longitude = null;
        mapImage = null;
    }

    public String getLocationError() {
        return locationError;
    }

    public void setLocationError(String locationError) {
        this.locationError = locationError;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    // Empties the screen, for example when a different trip is opened.
    public void clear() {
        photoPaths = new ArrayList<>();
        clearLocation();
        locationError = "";
        error = "";
        successMessage = "";
    }

    public void firePropertyChanged() {
        support.firePropertyChange("journal", null, this);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
