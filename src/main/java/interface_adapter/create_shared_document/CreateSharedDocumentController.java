package interface_adapter.create_shared_document;

import use_case.create_shared_document.CreateSharedDocumentInputBoundary;
import use_case.create_shared_document.CreateSharedDocumentInputData;

/**
 * The Controller for the Create Shared Document Use Case.
 */
public class CreateSharedDocumentController {

    private final CreateSharedDocumentInputBoundary interactor;

    public CreateSharedDocumentController(CreateSharedDocumentInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String username, String password,
                        String documentName, String documentPassword) {
        interactor.execute(new CreateSharedDocumentInputData(username, password, documentName, documentPassword));
    }
}
