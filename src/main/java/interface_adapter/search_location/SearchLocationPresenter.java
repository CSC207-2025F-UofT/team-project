package interface_adapter.search_location;

import interface_adapter.write_journal_entry.WriteJournalEntryState;
import interface_adapter.write_journal_entry.WriteJournalEntryViewModel;
import use_case.search_location.SearchLocationOutputBoundary;
import use_case.search_location.SearchLocationOutputData;

/**
 * Shows the result of a location search in the journal entry view, which is where the Location field lives.
 */
public class SearchLocationPresenter implements SearchLocationOutputBoundary {
    private final WriteJournalEntryViewModel viewModel;

    public SearchLocationPresenter(WriteJournalEntryViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SearchLocationOutputData outputData) {
        WriteJournalEntryState state = viewModel.getState();
        state.setLocation(outputData.getName(), outputData.getLatitude(), outputData.getLongitude(),
                outputData.getMapImage());
        state.setLocationError(null);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // Keep any location found earlier; a failed search should not throw it away.
        viewModel.getState().setLocationError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
