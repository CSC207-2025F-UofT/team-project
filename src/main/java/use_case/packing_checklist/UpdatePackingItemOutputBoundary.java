package use_case.packing_checklist;

public interface UpdatePackingItemOutputBoundary {

    void prepareSuccessView(String message);

    void prepareFailView(String errorMessage);
}
