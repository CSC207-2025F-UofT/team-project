package interface_adapter.generate_playlist;

/**
 * Dropdown option representing a song collection that can seed recommendations.
 */
public class GeneratePlaylistSourceOption {

    public static final String SELECTED_SOURCE_ID = "__SELECTED__";
    public static final String CURRENT_VIEW_SOURCE_ID = "__CURRENT_VIEW__";
    public static final String LIKED_SONGS_SOURCE_ID = "__LIKED_SONGS__";

    private final String id;
    private final String label;

    /**
     * Creates a source option for the Generate Playlist screen.
     *
     * @param id    identifier resolved by GeneratePlaylistController
     * @param label user-facing text shown in the dropdown
     */
    public GeneratePlaylistSourceOption(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}