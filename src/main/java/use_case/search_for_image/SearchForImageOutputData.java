package use_case.search_for_image;

import java.util.List;

public class SearchForImageOutputData {

    private final List<SearchImageResult> results;

    public SearchForImageOutputData(List<SearchImageResult> results) {
        this.results = results;
    }

    public List<SearchImageResult> getResults() {
        return this.results;
    }
}
