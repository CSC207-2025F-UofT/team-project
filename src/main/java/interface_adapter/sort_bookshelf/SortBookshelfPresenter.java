package interface_adapter.sort_bookshelf;

import java.util.ArrayList;
import java.util.List;

import use_case.sort_bookshelf.SortBookshelfOutputBoundary;
import use_case.sort_bookshelf.SortBookshelfOutputData;

/**
 * The Presenter for the Sort Bookshelf use case.
 * Converts the sorted book data into display data for the view.
 */
public class SortBookshelfPresenter implements SortBookshelfOutputBoundary {
    private static final String UNKNOWN_TITLE = "Untitled";
    private static final String UNKNOWN_AUTHOR = "Unknown author";

    private final SortBookshelfViewModel sortBookshelfViewModel;

    /**
     * Creates the presenter.
     * @param sortBookshelfViewModel the view model to update
     */
    public SortBookshelfPresenter(SortBookshelfViewModel sortBookshelfViewModel) {
        this.sortBookshelfViewModel = sortBookshelfViewModel;
    }

    @Override
    public void prepareSuccessView(SortBookshelfOutputData outputData) {
        final List<String> titles = new ArrayList<>();
        final List<String> authors = new ArrayList<>();
        for (int i = 0; i < outputData.getTitles().size(); i++) {
            final String title = outputData.getTitles().get(i);
            final String author = outputData.getAuthors().get(i);
            titles.add(title == null ? UNKNOWN_TITLE : title);
            authors.add(author == null ? UNKNOWN_AUTHOR : author);
        }

        final SortBookshelfState state = sortBookshelfViewModel.getState();
        state.setOpenLibraryIds(outputData.getOpenLibraryIds());
        state.setTitles(titles);
        state.setAuthors(authors);
        state.setCoverIds(outputData.getCoverIds());
        state.setRatings(outputData.getRatings());
        state.setSortOption(outputData.getSortOption());
        state.setError(null);
        sortBookshelfViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final SortBookshelfState state = sortBookshelfViewModel.getState();
        state.setError(errorMessage);
        sortBookshelfViewModel.notifyStateChanged();
    }
}