package use_case.packing_checklist;

public interface CreatePackingItemOutputBoundary {

    void prepareSuccessView(
            CreatePackingItemOutputData outputData);

    void prepareFailView(String errorMessage);
}
