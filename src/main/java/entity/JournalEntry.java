package entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A journal entry for one day of a trip, with up to 3 photos and an optional location.
 * A trip has at most one entry per date.
 */
public class JournalEntry {

    public static final int MAX_PHOTOS = 3;

    private final String tripId;
    private final LocalDate date;
    private final String text;
    private final List<String> photoPaths = new ArrayList<>();
    private Location location;

    public JournalEntry(String tripId, LocalDate date, String text) {

        if (tripId == null || tripId.trim().isEmpty()) {
            throw new IllegalArgumentException("Trip ID cannot be empty.");
        }

        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }

        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Journal text cannot be empty.");
        }

        this.tripId = tripId;
        this.date = date;
        this.text = text;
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

    public void addPhotoPath(String photoPath) {

        if (photoPaths.size() >= MAX_PHOTOS) {
            throw new IllegalStateException(
                    "A journal entry can have at most " + MAX_PHOTOS + " photos.");
        }

        photoPaths.add(photoPath);
    }

    /**
     * Returns where this entry happened, or null if it has no location.
     */
    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
}
