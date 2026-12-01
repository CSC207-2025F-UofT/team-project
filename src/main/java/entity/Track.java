package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A song (track) that can be found in a music catalogue.
 */
public class Track {

    private final String id;
    private final String title;
    private final List<String> artistNames;
    private final String albumName;
    private final long durationMs;

    /**
     * Creates a new track.
     *
     * @param id          the catalogue identifier of the track
     * @param title       the title of the track
     * @param artistNames the names of the artists who performed the track
     * @param albumName   the name of the album the track appears on
     * @param durationMs  the length of the track in milliseconds
     * @throws IllegalArgumentException if id or title is empty, artistNames is null,
     *                                  or durationMs is negative
     */
    public Track(String id,
                 String title,
                 List<String> artistNames,
                 String albumName,
                 long durationMs) {

        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("Track ID cannot be empty");
        }
        if (title == null || title.isEmpty()) {
            throw new IllegalArgumentException("Track title cannot be empty");
        }
        if (artistNames == null) {
            throw new IllegalArgumentException("Artist names cannot be null");
        }
        if (durationMs < 0) {
            throw new IllegalArgumentException("Track duration cannot be negative");
        }

        this.id = id;
        this.title = title;
        this.artistNames = Collections.unmodifiableList(new ArrayList<>(artistNames));
        this.albumName = albumName == null ? "" : albumName;
        this.durationMs = durationMs;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getArtistNames() {
        return artistNames;
    }

    public String getAlbumName() {
        return albumName;
    }

    public long getDurationMs() {
        return durationMs;
    }
}
