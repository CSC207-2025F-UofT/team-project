package use_case.generate_playlist;

import entity.Playlist;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Output data returned by the Generate Personalized Playlist interactor.
 */
public class GeneratePlaylistOutputData {

    private final Playlist playlist;
    private final List<RecommendedSong> recommendations;
    private final String appliedGenreFilter;
    private final String appliedArtistFilter;

    /**
     * Creates output data containing the generated playlist and per-track explanations.
     *
     * @param playlist            the saved Playlist entity
     * @param recommendations     ranked list of RecommendedSong items with match details
     * @param appliedGenreFilter  the genre filter applied (empty if none)
     * @param appliedArtistFilter the artist filter applied (empty if none)
     */
    public GeneratePlaylistOutputData(Playlist playlist,
                                      List<RecommendedSong> recommendations,
                                      String appliedGenreFilter,
                                      String appliedArtistFilter) {
        this.playlist = playlist;
        this.recommendations = recommendations == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(recommendations));
        this.appliedGenreFilter = appliedGenreFilter == null ? "" : appliedGenreFilter;
        this.appliedArtistFilter = appliedArtistFilter == null ? "" : appliedArtistFilter;
    }

    public Playlist getPlaylist() {
        return playlist;
    }

    public List<RecommendedSong> getRecommendations() {
        return recommendations;
    }

    public String getAppliedGenreFilter() {
        return appliedGenreFilter;
    }

    public String getAppliedArtistFilter() {
        return appliedArtistFilter;
    }
}