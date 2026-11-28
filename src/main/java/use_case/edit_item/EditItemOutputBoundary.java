package use_case.edit_item;

public interface EditItemOutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}
