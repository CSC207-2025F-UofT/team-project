package interface_adapter.journal;

import use_case.journal.ExportJournalOutputBoundary;
import use_case.journal.ExportJournalOutputData;

import java.io.File;

public class ExportJournalPresenter
        implements ExportJournalOutputBoundary {

    private final JournalViewModel viewModel;

    public ExportJournalPresenter(JournalViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ExportJournalOutputData outputData) {

        int count = outputData.getEntryCount();
        String fileName = new File(outputData.getDestinationPath()).getName();

        viewModel.setError("");
        viewModel.setSuccessMessage(
                "Exported " + count + (count == 1 ? " entry" : " entries")
                        + " to " + fileName + ".");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setSuccessMessage("");
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
