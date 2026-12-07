package use_case.journal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WriteJournalEntryInputData {

    private final String userId;
    private final String tripId;
    private final LocalDate date;
    private final String text;
    private final List<String> photoPaths;

    // The tagged place; all three are null when the entry has no location.
    private final String locationName;
    private final Double latitude;
    private final Double longitude;

    public WriteJournalEntryInputData(
            String userId,
            String tripId,
            LocalDate date,
            String text,
            List<String> photoPaths,
            String locationName,
            Double latitude,
            Double longitude) {

        this.userId = userId;
        this.tripId = tripId;
        this.date = date;
        this.text = text;
        this.photoPaths = photoPaths == null
                ? new ArrayList<>()
                : new ArrayList<>(photoPaths);
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getUserId() {
        return userId;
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

    public boolean hasLocation() {
        return locationName != null && latitude != null && longitude != null;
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
