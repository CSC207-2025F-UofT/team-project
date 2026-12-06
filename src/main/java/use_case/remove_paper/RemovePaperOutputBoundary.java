package use_case.remove_paper;

public interface RemovePaperOutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}
