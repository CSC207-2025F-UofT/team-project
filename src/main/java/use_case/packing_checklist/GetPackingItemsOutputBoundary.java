package use_case.packing_checklist;

public interface GetPackingItemsOutputBoundary {

    void prepareSuccessView(
            GetPackingItemsOutputData outputData);

    void prepareFailView(String errorMessage);
}
