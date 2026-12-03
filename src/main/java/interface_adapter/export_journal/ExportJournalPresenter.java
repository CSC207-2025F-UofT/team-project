package interface_adapter.export_journal;

import use_case.export_journal.ExportJournalOutputBoundary;
import use_case.export_journal.ExportJournalOutputData;

/**
 * Updates the export view model with the result of exporting a journal.
 */
public class ExportJournalPresenter implements ExportJournalOutputBoundary {
    private final ExportJournalViewModel viewModel;

    public ExportJournalPresenter(ExportJournalViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ExportJournalOutputData outputData) {
        int entries = outputData.getEntryCount();
        String message = "Exported " + entries + (entries == 1 ? " entry" : " entries")
                + " to " + fileName(outputData.getDestinationPath()) + ".";
        int missing = outputData.getMissingPhotoCount();
        if (missing > 0) {
            message += " " + missing + (missing == 1 ? " photo was" : " photos were") + " missing and left out.";
        }

        ExportJournalState state = viewModel.getState();
        state.setStatusMessage(message);
        state.setErrorMessage(null);
        state.setPendingReplacePath(null);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareConfirmReplaceView(String destinationPath) {
        ExportJournalState state = viewModel.getState();
        state.setPendingReplacePath(destinationPath);
        state.setErrorMessage(null);
        state.setStatusMessage(null);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        ExportJournalState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setStatusMessage(null);
        state.setPendingReplacePath(null);
        viewModel.firePropertyChanged();
    }

    private static String fileName(String path) {
        int separator = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return path.substring(separator + 1);
    }
}
