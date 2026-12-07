package use_case.create_shared_document;

public interface CreateSharedDocumentOutputBoundary {

    void prepareSuccessView(CreateSharedDocumentOutputData outputData);

    void prepareFailView(String errorMessage);
}
