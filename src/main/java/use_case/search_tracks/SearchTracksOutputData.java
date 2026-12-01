package use_case.search_tracks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The Output Data for the Search Tracks Use Case.
 */
public class SearchTracksOutputData {

    private final String query;
    private final List<TrackOutputData> tracks;

    public SearchTracksOutputData(String query, List<TrackOutputData> tracks) {
        this.query = query;
        this.tracks = Collections.unmodifiableList(new ArrayList<>(tracks));
    }

    public String getQuery() {
        return query;
    }

    /**
     * Returns the matching tracks, most relevant first.
     *
     * @return an unmodifiable list of tracks
     */
    public List<TrackOutputData> getTracks() {
        return tracks;
    }
}
