package use_case.join_shared_document;

public interface JoinSharedDocumentOutputBoundary {

    void prepareSuccessView(JoinSharedDocumentOutputData outputData);

    void prepareFailView(String errorMessage);
}
