package use_case.search_tracks;

/**
 * The Input Data for the Search Tracks Use Case.
 */
public class SearchTracksInputData {

    private final String query;

    public SearchTracksInputData(String query) {
        this.query = query;
    }

    public String getQuery() {
        return query;
    }
}
