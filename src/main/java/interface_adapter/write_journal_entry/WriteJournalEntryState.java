package interface_adapter.write_journal_entry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * What the journal entry view shows: the entry being edited and any message for the user.
 */
public class WriteJournalEntryState {
    private String tripId = "";
    private LocalDate date = LocalDate.now();
    private String text = "";
    private List<String> photoPaths = new ArrayList<>();
    private String errorMessage;
    private String statusMessage;
    private String locationName;
    private Double latitude;
    private Double longitude;
    private byte[] mapImage;
    private String locationError;

    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<String> getPhotoPaths() {
        return new ArrayList<>(photoPaths);
    }

    public void setPhotoPaths(List<String> photoPaths) {
        this.photoPaths = new ArrayList<>(photoPaths);
    }

    public void addPhotoPath(String path) {
        photoPaths.add(path);
    }

    public void removePhotoPath(String path) {
        photoPaths.remove(path);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    /**
     * Returns the name of the place the entry is tagged with.
     * @return the place's name, or null if the entry has no location
     */
    public String getLocationName() {
        return locationName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    /**
     * Tags the entry with a place and its map preview.
     * @param name the place's full name
     * @param latitude the place's latitude
     * @param longitude the place's longitude
     * @param mapImage a map of the place (PNG bytes), or null if there is no preview
     */
    public void setLocation(String name, double latitude, double longitude, byte[] mapImage) {
        this.locationName = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.mapImage = mapImage == null ? null : mapImage.clone();
    }

    /**
     * Removes the entry's location and map preview.
     */
    public void clearLocation() {
        locationName = null;
        latitude = null;
        longitude = null;
        mapImage = null;
    }

    /**
     * Returns the map preview of the entry's location.
     * @return PNG bytes, or null if there is no preview
     */
    public byte[] getMapImage() {
        return mapImage == null ? null : mapImage.clone();
    }

    public String getLocationError() {
        return locationError;
    }

    public void setLocationError(String locationError) {
        this.locationError = locationError;
    }
}
