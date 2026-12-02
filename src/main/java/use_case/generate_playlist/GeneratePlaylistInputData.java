package use_case.generate_playlist;

/**
 * Input data for the Generate Personalized Playlist use case.
 */
public class GeneratePlaylistInputData {

    private final String playlistName;
    private final String genreFilter;
    private final String artistFilter;
    private final int playlistSize;

    /**
     * Creates input data for playlist generation.
     *
     * @param playlistName desired name for the generated playlist (defaults if blank)
     * @param genreFilter  optional genre substring filter (null or empty for none)
     * @param artistFilter optional artist substring filter (null or empty for none)
     * @param playlistSize target number of recommended songs
     */
    public GeneratePlaylistInputData(String playlistName,
                                     String genreFilter,
                                     String artistFilter,
                                     int playlistSize) {
        this.playlistName = playlistName == null ? "" : playlistName.trim();
        this.genreFilter = genreFilter == null ? "" : genreFilter.trim();
        this.artistFilter = artistFilter == null ? "" : artistFilter.trim();
        this.playlistSize = playlistSize;
    }

    public String getPlaylistName() {
        return playlistName;
    }

    public String getGenreFilter() {
        return genreFilter;
    }

    public String getArtistFilter() {
        return artistFilter;
    }

    public int getPlaylistSize() {
        return playlistSize;
    }
}