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
        final List<BookshelfItem> items = new ArrayList<>();
        for (SortedBookData book : outputData.getBooks()) {
            items.add(new BookshelfItem(
                    book.getOpenLibraryId(),
                    book.getTitle() == null ? UNKNOWN_TITLE : book.getTitle(),
                    book.getAuthor() == null ? UNKNOWN_AUTHOR : book.getAuthor(),
                    book.getCoverId(),
                    book.getRating()));
        }

        final SortBookshelfState state = sortBookshelfViewModel.getState();
        state.setItems(items);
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