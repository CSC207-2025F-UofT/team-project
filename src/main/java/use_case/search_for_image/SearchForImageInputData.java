package use_case.search_for_image;

public class SearchForImageInputData {

    private final String query;

    public SearchForImageInputData(String query) {
        this.query = query;
    }

    public String getQuery() {
        return this.query;
    }
}
