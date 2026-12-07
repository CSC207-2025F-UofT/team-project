package interface_adapter.journal;

import use_case.journal.WriteJournalEntryOutputBoundary;
import use_case.journal.WriteJournalEntryOutputData;

import java.time.format.DateTimeFormatter;

public class WriteJournalEntryPresenter
        implements WriteJournalEntryOutputBoundary {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final JournalViewModel viewModel;

    public WriteJournalEntryPresenter(JournalViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(WriteJournalEntryOutputData outputData) {

        String action = outputData.isReplacedExisting() ? "Updated" : "Saved";

        // Show the stored copies, so thumbnails still work if the originals move.
        viewModel.setPhotoPaths(outputData.getStoredPhotoPaths());
        viewModel.setError("");
        viewModel.setSuccessMessage(
                action + " your entry for "
                        + outputData.getDate().format(DATE_FORMAT) + ".");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setSuccessMessage("");
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
