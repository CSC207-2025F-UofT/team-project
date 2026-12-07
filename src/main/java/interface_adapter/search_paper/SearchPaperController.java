package interface_adapter.search_paper;

import use_case.search_paper.SearchPaperInputBoundary;
import use_case.search_paper.SearchPaperInputData;

/**
 * Controller converting user search input from the View into SearchPaperInputData.
 */
public class SearchPaperController {
    private final SearchPaperInputBoundary searchPaperInputBoundary;

    public SearchPaperController(SearchPaperInputBoundary searchPaperInputBoundary) {
        this.searchPaperInputBoundary = searchPaperInputBoundary;
    }

    public void execute(String query) {
        SearchPaperInputData inputData = new SearchPaperInputData(query);
        searchPaperInputBoundary.execute(inputData);
    }

    public void execute(String query, int maxCount) {
        SearchPaperInputData inputData = new SearchPaperInputData(query, maxCount);
        searchPaperInputBoundary.execute(inputData);
    }
}
