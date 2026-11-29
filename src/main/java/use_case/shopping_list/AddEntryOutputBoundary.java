package use_case.shopping_list;

public interface AddEntryOutputBoundary {
    void prepareSuccessView(AddEntryOutputData outputData);

    void prepareFailView(String errorMessage);
}
