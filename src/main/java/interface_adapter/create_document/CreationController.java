package interface_adapter.create_document;

import entity.User;
import use_case.create_document.CreationInputBoundary;
import use_case.create_document.CreationInputData;

/**
 * Controller for the creating a document use case.
 */
public class CreationController {

    private final CreationInputBoundary creationUseCaseInteractor;

    public CreationController(CreationInputBoundary creationUseCaseInteractor) {
        this.creationUseCaseInteractor = creationUseCaseInteractor;
    }

    /**
     * Executes the creating a document use case.
     * @param documentName the name of the document
     * @param creatorName the name of document's creator
     */
    public void execute(String documentName, String creatorName) {
        final CreationInputData creationInputData = new CreationInputData(documentName, creatorName);

        creationUseCaseInteractor.execute(creationInputData);
    }

    public void switchToNewDocumentView() {
        creationUseCaseInteractor.switchToNewDocumentView();
    }
}