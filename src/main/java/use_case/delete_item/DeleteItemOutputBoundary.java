package use_case.delete_item;

public interface DeleteItemOutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}
