package use_case.shopping_list;

public interface RemoveEntryOutputBoundary {
    void prepareSuccessView(RemoveEntryOutputData outputData);

    void prepareFailView(String errorMessage);
}
