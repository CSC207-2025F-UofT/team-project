package use_case.generate_playlist;

import entity.Song;
import java.util.List;

/**
 * Gateway for retrieving candidate songs from an external catalog (e.g., Spotify search).
 */
public interface CandidateSongDataAccessInterface {

    /**
     * Fetches candidate songs matching seed genres, artists, and release-year range.
     *
     * @param seedGenres  top genres from the user's liked songs
     * @param seedArtists top artist names from the user's liked songs
     * @param minYear     earliest release year to target (0 if unconstrained)
     * @param maxYear     latest release year to target (0 if unconstrained)
     * @param limit       target maximum number of candidate songs to retrieve
     * @return list of candidate songs
     */
    List<Song> fetchCandidates(List<String> seedGenres,
                               List<String> seedArtists,
                               int minYear,
                               int maxYear,
                               int limit);
}