package use_case.mark_item;

public interface MarkItemOutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}
