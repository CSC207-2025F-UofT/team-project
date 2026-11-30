package use_case.search_paper;

public class SearchPaperInputData {
    public static final int DEFAULT_MAX_COUNT = 10;

    private final String query;
    private final int maxCount;

    public SearchPaperInputData(String query) {
        this(query, DEFAULT_MAX_COUNT);
    }

    public SearchPaperInputData(String query, int maxCount) {
        this.query = query;
        this.maxCount = maxCount;
    }

    public String getQuery() {
        return query;
    }

    public int getMaxCount() {
        return maxCount;
    }
}
