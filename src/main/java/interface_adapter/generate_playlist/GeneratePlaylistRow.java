package interface_adapter.generate_playlist;

/**
 * Immutable display model representing a single recommended track row in the UI table.
 */
public class GeneratePlaylistRow {

    private final String title;
    private final String artists;
    private final String album;
    private final int releaseYear;
    private final int matchPercentage;
    private final String explanation;

    /**
     * Creates a table row for a recommended song.
     *
     * @param title           the track title
     * @param artists         comma-separated artist names
     * @param album           the album name
     * @param releaseYear     the release year (0 if unknown)
     * @param matchPercentage similarity percentage (0 to 100)
     * @param explanation     short human-readable match breakdown
     */
    public GeneratePlaylistRow(String title,
                               String artists,
                               String album,
                               int releaseYear,
                               int matchPercentage,
                               String explanation) {
        this.title = title;
        this.artists = artists;
        this.album = album;
        this.releaseYear = releaseYear;
        this.matchPercentage = matchPercentage;
        this.explanation = explanation;
    }

    public String getTitle() {
        return title;
    }

    public String getArtists() {
        return artists;
    }

    public String getAlbum() {
        return album;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public int getMatchPercentage() {
        return matchPercentage;
    }

    public String getExplanation() {
        return explanation;
    }
}