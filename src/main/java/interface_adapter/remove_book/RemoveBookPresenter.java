package interface_adapter.remove_book;

import interface_adapter.rate_review.ShelvedBookViewModel;
import use_case.remove_book.RemoveBookOutputBoundary;
import use_case.remove_book.RemoveBookOutputData;

/**
 * The Presenter for the Remove Book use case.
 */
public class RemoveBookPresenter implements RemoveBookOutputBoundary {
    private final RemoveBookViewModel removeBookViewModel;

    public RemoveBookPresenter(RemoveBookViewModel removeBookViewModel) {
        this.removeBookViewModel = removeBookViewModel;
    }

    @Override
    public void prepareSuccessView(RemoveBookOutputData outputData) {
        final RemoveBookState state = removeBookViewModel.getState();
        state.setRemovedOpenLibraryId(outputData.getOpenLibraryId());
        state.setMessage(outputData.getTitle() + " was removed from your bookshelf.");
        state.setError(null);
        removeBookViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final RemoveBookState state = removeBookViewModel.getState();
        state.setRemovedOpenLibraryId(null);
        state.setMessage(null);
        state.setError(errorMessage);
        removeBookViewModel.notifyStateChanged();
    }
}
