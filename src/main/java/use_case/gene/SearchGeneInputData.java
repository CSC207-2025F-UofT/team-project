package use_case.gene;

public class SearchGeneInputData {

    private final String keyword;

    public SearchGeneInputData(String keyword) {
        this.keyword = keyword;
    }

    public String getKeyword() {
        return keyword;
    }
}