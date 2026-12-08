package use_case.library;

/**
 * Lightweight summary of a playlist shown in the Library sidebar.
 */
public class PlaylistSummary {

    private final String id;
    private final String name;
    private final int trackCount;
    private final boolean editable;

    /**
     * Creates a sidebar summary for a playlist or special collection.
     *
     * @param id         the playlist identifier
     * @param name       the display name
     * @param trackCount number of tracks in the collection
     * @param editable   true for user playlists, false for read-only collections like Liked Songs
     */
    public PlaylistSummary(String id, String name, int trackCount, boolean editable) {
        this.id = id;
        this.name = name;
        this.trackCount = trackCount;
        this.editable = editable;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTrackCount() {
        return trackCount;
    }

    public boolean isEditable() {
        return editable;
    }
}