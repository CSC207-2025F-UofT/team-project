package interface_adapter.library;

/**
 * Display model for a single playlist entry in the Library sidebar.
 */
public class PlaylistItem {

    private final String id;
    private final String name;
    private final int trackCount;
    private final boolean editable;

    /**
     * Creates a sidebar display item for a playlist.
     *
     * @param id         the playlist identifier
     * @param name       the display name
     * @param trackCount number of tracks in the playlist
     * @param editable   true if the user can modify or delete this playlist
     */
    public PlaylistItem(String id, String name, int trackCount, boolean editable) {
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

    @Override
    public String toString() {
        return name + " (" + trackCount + ")";
    }
}