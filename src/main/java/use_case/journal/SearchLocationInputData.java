package use_case.journal;

public class SearchLocationInputData {

    private final String query;

    public SearchLocationInputData(String query) {
        this.query = query;
    }

    public String getQuery() {
        return query;
    }
}
