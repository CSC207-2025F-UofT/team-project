package interface_adapter.sort_bookshelf;

import java.util.ArrayList;
import java.util.List;

import use_case.sort_bookshelf.SortBookshelfOutputBoundary;
import use_case.sort_bookshelf.SortBookshelfOutputData;
import use_case.sort_bookshelf.SortedBookData;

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
        final List<String> openLibraryIds = new ArrayList<>();
        final List<String> titles = new ArrayList<>();
        final List<String> authors = new ArrayList<>();
        final List<Integer> coverIds = new ArrayList<>();
        final List<Integer> ratings = new ArrayList<>();
        for (SortedBookData book : outputData.getBooks()) {
            openLibraryIds.add(book.getOpenLibraryId());
            titles.add(book.getTitle() == null ? UNKNOWN_TITLE : book.getTitle());
            authors.add(book.getAuthor() == null ? UNKNOWN_AUTHOR : book.getAuthor());
            coverIds.add(book.getCoverId());
            ratings.add(book.getRating());
        }

        final SortBookshelfState state = sortBookshelfViewModel.getState();
        state.setOpenLibraryIds(openLibraryIds);
        state.setTitles(titles);
        state.setAuthors(authors);
        state.setCoverIds(coverIds);
        state.setRatings(ratings);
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