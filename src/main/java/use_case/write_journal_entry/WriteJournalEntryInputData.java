package use_case.write_journal_entry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * What the user submitted when saving a journal entry.
 */
public class WriteJournalEntryInputData {
    private final String tripId;
    private final LocalDate date;
    private final String text;
    private final List<String> photoPaths;
    private final String locationName;
    private final Double latitude;
    private final Double longitude;

    /**
     * Creates the input data for an entry without a location.
     * @param tripId the trip the entry belongs to
     * @param date the day the entry is about
     * @param text the entry text
     * @param photoPaths paths of the images the user chose, in order
     */
    public WriteJournalEntryInputData(String tripId, LocalDate date, String text, List<String> photoPaths) {
        this(tripId, date, text, photoPaths, null, null, null);
    }

    /**
     * Creates the input data.
     * @param tripId the trip the entry belongs to
     * @param date the day the entry is about
     * @param text the entry text
     * @param photoPaths paths of the images the user chose, in order
     * @param locationName the name of the place the entry is tagged with, or null for no location
     * @param latitude the place's latitude, or null for no location
     * @param longitude the place's longitude, or null for no location
     */
    public WriteJournalEntryInputData(String tripId, LocalDate date, String text, List<String> photoPaths,
                                      String locationName, Double latitude, Double longitude) {
        this.tripId = tripId;
        this.date = date;
        this.text = text;
        this.photoPaths = photoPaths == null ? new ArrayList<>() : new ArrayList<>(photoPaths);
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getTripId() {
        return tripId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getText() {
        return text;
    }

    public List<String> getPhotoPaths() {
        return new ArrayList<>(photoPaths);
    }

    /**
     * Returns whether the user tagged the entry with a location.
     * @return true if a location name and both coordinates were given
     */
    public boolean hasLocation() {
        return locationName != null && !locationName.isBlank() && latitude != null && longitude != null;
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
}
