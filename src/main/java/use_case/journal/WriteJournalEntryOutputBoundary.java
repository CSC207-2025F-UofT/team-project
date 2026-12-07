package use_case.journal;

public interface WriteJournalEntryOutputBoundary {

    void prepareSuccessView(WriteJournalEntryOutputData outputData);

    void prepareFailView(String errorMessage);
}
