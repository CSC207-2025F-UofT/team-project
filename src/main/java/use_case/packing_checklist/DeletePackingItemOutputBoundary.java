package use_case.packing_checklist;

public interface DeletePackingItemOutputBoundary {

    void prepareSuccessView(String message);

    void prepareFailView(String errorMessage);
}
