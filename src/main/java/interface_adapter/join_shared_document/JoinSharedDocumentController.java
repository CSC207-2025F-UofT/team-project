package interface_adapter.join_shared_document;

import use_case.join_shared_document.JoinSharedDocumentInputBoundary;
import use_case.join_shared_document.JoinSharedDocumentInputData;

/**
 * The Controller for the Join Shared Document Use Case.
 */
public class JoinSharedDocumentController {

    private final JoinSharedDocumentInputBoundary interactor;

    public JoinSharedDocumentController(JoinSharedDocumentInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String username, String password,
                        String documentName, String documentPassword) {
        interactor.execute(new JoinSharedDocumentInputData(username, password, documentName, documentPassword));
    }
}
