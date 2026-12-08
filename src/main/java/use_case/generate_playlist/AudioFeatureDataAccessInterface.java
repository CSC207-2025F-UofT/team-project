package use_case.generate_playlist;

import entity.AudioFeatures;
import java.util.List;
import java.util.Map;

/**
 * Gateway for retrieving numerical audio features keyed by Spotify Track ID.
 * Decorated in the outer layer with local JSON caching.
 */
public interface AudioFeatureDataAccessInterface {

    /**
     * Fetches audio features for the given Spotify Track IDs.
     * Tracks without available features are simply omitted from the returned map.
     *
     * @param spotifyIds list of Spotify track IDs
     * @return map of spotifyId to AudioFeatures
     */
    Map<String, AudioFeatures> getAudioFeatures(List<String> spotifyIds);
}