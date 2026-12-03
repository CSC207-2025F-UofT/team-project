package use_case.access_deck;

public interface AccessDeckOutputBoundary {
    void prepareSuccessView(AccessDeckOutputData outputData);

    void prepareFailView(String error);
}
