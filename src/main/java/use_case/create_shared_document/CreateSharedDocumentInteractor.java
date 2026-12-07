package use_case.create_shared_document;

import entity.Document;
import entity.User;

/**
 * Logs the user in and creates a password-protected document they can share.
 */
public class CreateSharedDocumentInteractor implements CreateSharedDocumentInputBoundary {
    private final CreateSharedDocumentDataAccessInterface dataAccessObject;
    private final CreateSharedDocumentOutputBoundary presenter;

    public CreateSharedDocumentInteractor(CreateSharedDocumentDataAccessInterface dataAccessInterface,
                                          CreateSharedDocumentOutputBoundary outputBoundary) {
        this.dataAccessObject = dataAccessInterface;
        this.presenter = outputBoundary;
    }

    @Override
    public void execute(CreateSharedDocumentInputData inputData) {
        final String username = inputData.getUsername();
        final String documentName = inputData.getDocumentName();
        final String documentPassword = inputData.getDocumentPassword();

        if (!dataAccessObject.userExistsByName(username)) {
            presenter.prepareFailView(username + ": Account does not exist.");
        }
        else if (!inputData.getPassword().equals(dataAccessObject.getUser(username).getPassword())) {
            presenter.prepareFailView("Incorrect password for \"" + username + "\".");
        }
        else if (documentName == null || documentName.trim().isEmpty()) {
            presenter.prepareFailView("Document name cannot be empty.");
        }
        else if (dataAccessObject.existsByName(documentName)) {
            presenter.prepareFailView("A document already exists with that name.");
        }
        else if (documentPassword == null || documentPassword.isEmpty()) {
            presenter.prepareFailView("Document password cannot be empty.");
        }
        else {
            final User creator = dataAccessObject.getUser(username);
            final Document document = new Document(documentName, creator);
            document.setPassword(documentPassword);
            dataAccessObject.save(document);
            dataAccessObject.setCurrentUsername(username);

            presenter.prepareSuccessView(new CreateSharedDocumentOutputData(
                    username, documentName, document.getContents()));
        }
    }
}
