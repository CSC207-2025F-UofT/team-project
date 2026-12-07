package use_case.journal;

public interface ExportJournalOutputBoundary {

    void prepareSuccessView(ExportJournalOutputData outputData);

    void prepareFailView(String errorMessage);
}
