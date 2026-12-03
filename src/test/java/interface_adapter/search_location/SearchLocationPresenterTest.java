package interface_adapter.search_location;

import interface_adapter.write_journal_entry.WriteJournalEntryState;
import interface_adapter.write_journal_entry.WriteJournalEntryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.search_location.SearchLocationOutputData;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SearchLocationPresenterTest {
    private WriteJournalEntryViewModel viewModel;
    private SearchLocationPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new WriteJournalEntryViewModel();
        presenter = new SearchLocationPresenter(viewModel);
    }

    @Test
    void successTagsTheEntryBeingWritten() {
        presenter.prepareSuccessView(new SearchLocationOutputData("CN Tower", 43.64, -79.39, new byte[] {1, 2}));

        WriteJournalEntryState state = viewModel.getState();
        assertEquals("CN Tower", state.getLocationName());
        assertEquals(43.64, state.getLatitude());
        assertEquals(-79.39, state.getLongitude());
        assertArrayEquals(new byte[] {1, 2}, state.getMapImage());
        assertNull(state.getLocationError());
    }

    @Test
    void failureKeepsTheEarlierLocation() {
        presenter.prepareSuccessView(new SearchLocationOutputData("CN Tower", 43.64, -79.39, null));
        presenter.prepareFailView("Could not find Atlantis.");

        WriteJournalEntryState state = viewModel.getState();
        assertEquals("Could not find Atlantis.", state.getLocationError());
        assertEquals("CN Tower", state.getLocationName());
    }

    @Test
    void successClearsAnEarlierError() {
        presenter.prepareFailView("Could not reach the map service.");
        presenter.prepareSuccessView(new SearchLocationOutputData("CN Tower", 43.64, -79.39, null));

        assertNull(viewModel.getState().getLocationError());
    }
}
