package interface_adapter.export_journal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.export_journal.ExportJournalOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ExportJournalPresenterTest {
    private static final String DESTINATION = "C:\\exports\\tokyo.html";

    private ExportJournalViewModel viewModel;
    private ExportJournalPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new ExportJournalViewModel();
        presenter = new ExportJournalPresenter(viewModel);
    }

    @Test
    void successMessageNamesTheFile() {
        presenter.prepareSuccessView(new ExportJournalOutputData("trip", DESTINATION, 3, 0));

        assertEquals("Exported 3 entries to tokyo.html.", viewModel.getState().getStatusMessage());
        assertNull(viewModel.getState().getErrorMessage());
    }

    @Test
    void successMessageUsesSingularForOneEntryAndPhoto() {
        presenter.prepareSuccessView(new ExportJournalOutputData("trip", DESTINATION, 1, 1));

        assertEquals("Exported 1 entry to tokyo.html. 1 photo was missing and left out.",
                viewModel.getState().getStatusMessage());
    }

    @Test
    void successMessageMentionsMissingPhotos() {
        presenter.prepareSuccessView(new ExportJournalOutputData("trip", DESTINATION, 4, 2));

        assertEquals("Exported 4 entries to tokyo.html. 2 photos were missing and left out.",
                viewModel.getState().getStatusMessage());
    }

    @Test
    void confirmReplaceSetsThePendingFile() {
        presenter.prepareConfirmReplaceView(DESTINATION);

        assertEquals(DESTINATION, viewModel.getState().getPendingReplacePath());
    }

    @Test
    void failureClearsEarlierSuccess() {
        presenter.prepareSuccessView(new ExportJournalOutputData("trip", DESTINATION, 3, 0));
        presenter.prepareFailView("Could not export to tokyo.html.");

        assertEquals("Could not export to tokyo.html.", viewModel.getState().getErrorMessage());
        assertNull(viewModel.getState().getStatusMessage());
    }
}
