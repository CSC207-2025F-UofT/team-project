package use_case.generate_playlist;

import entity.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Input data for the Generate Personalized Playlist use case.
 */
public class GeneratePlaylistInputData {

    private final String playlistName;
    private final String genreFilter;
    private final String artistFilter;
    private final int playlistSize;
    private final List<Song> seedSongs;

    /**
     * Creates input data using the user's stored liked songs as the seed collection.
     *
     * @param playlistName desired name for the generated playlist (defaults if blank)
     * @param genreFilter  optional genre substring filter
     * @param artistFilter optional artist substring filter
     * @param playlistSize target number of recommended songs
     */
    public GeneratePlaylistInputData(String playlistName,
                                     String genreFilter,
                                     String artistFilter,
                                     int playlistSize) {
        this(playlistName, genreFilter, artistFilter, playlistSize, null);
    }

    /**
     * Creates input data with an explicit seed song collection (e.g., an open playlist).
     *
     * @param playlistName desired name for the generated playlist (defaults if blank)
     * @param genreFilter  optional genre substring filter
     * @param artistFilter optional artist substring filter
     * @param playlistSize target number of recommended songs
     * @param seedSongs    optional collection to base recommendations on (null/empty uses liked songs)
     */
    public GeneratePlaylistInputData(String playlistName,
                                     String genreFilter,
                                     String artistFilter,
                                     int playlistSize,
                                     List<Song> seedSongs) {
        this.playlistName = playlistName == null ? "" : playlistName.trim();
        this.genreFilter = genreFilter == null ? "" : genreFilter.trim();
        this.artistFilter = artistFilter == null ? "" : artistFilter.trim();
        this.playlistSize = playlistSize;
        this.seedSongs = seedSongs == null
                ? Collections.<Song>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(seedSongs));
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

    public List<Song> getSeedSongs() {
        return seedSongs;
    }
}