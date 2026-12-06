package use_case.search_for_image;

import java.util.List;

public class SearchForImageInteractor implements SearchForImageInputBoundary {
    private final SearchForImageDataAccessInterface searchForImageDataAccessObject;
    private final SearchForImageOutputBoundary searchForImagePresenter;

    public SearchForImageInteractor(SearchForImageDataAccessInterface searchForImageDataAccessObject,
                                    SearchForImageOutputBoundary searchForImagePresenter) {
        this.searchForImageDataAccessObject = searchForImageDataAccessObject;
        this.searchForImagePresenter = searchForImagePresenter;
    }

    @Override
    public void execute(SearchForImageInputData inputData) {
        String query = inputData.getQuery();

        try {
            List<SearchImageResult> results = searchForImageDataAccessObject.searchForImages(query);
            searchForImagePresenter.prepareSuccessView(new SearchForImageOutputData(results));

        } catch (RuntimeException exception) {
            searchForImagePresenter.prepareFailView(exception.getMessage());
        }
    }
}
