package use_case.join_shared_document;

import entity.Document;
import entity.User;

/**
 * Logs the user in and gives them access to a shared document if its password matches.
 */
public class JoinSharedDocumentInteractor implements JoinSharedDocumentInputBoundary {
    private final JoinSharedDocumentDataAccessInterface dataAccessObject;
    private final JoinSharedDocumentOutputBoundary presenter;

    public JoinSharedDocumentInteractor(JoinSharedDocumentDataAccessInterface dataAccessInterface,
                                        JoinSharedDocumentOutputBoundary outputBoundary) {
        this.dataAccessObject = dataAccessInterface;
        this.presenter = outputBoundary;
    }

    @Override
    public void execute(JoinSharedDocumentInputData inputData) {
        final String username = inputData.getUsername();
        final String documentName = inputData.getDocumentName();

        if (!dataAccessObject.userExistsByName(username)) {
            presenter.prepareFailView(username + ": Account does not exist.");
        }
        else if (!inputData.getPassword().equals(dataAccessObject.getUser(username).getPassword())) {
            presenter.prepareFailView("Incorrect password for \"" + username + "\".");
        }
        else if (!dataAccessObject.existsByName(documentName)) {
            presenter.prepareFailView("No document with that name exists.");
        }
        else {
            final Document document = dataAccessObject.get(documentName);

            if (document.getPassword() == null) {
                presenter.prepareFailView("That document isn't shared.");
            }
            else if (!document.getPassword().equals(inputData.getDocumentPassword())) {
                presenter.prepareFailView("Incorrect password for document \"" + documentName + "\".");
            }
            else {
                final User user = dataAccessObject.getUser(username);

                // Joining again, or joining your own document, just opens it.
                if (document.getCreator() != user && !document.getAccessedBy().contains(user)) {
                    document.addAccessedBy(user);
                    dataAccessObject.save(document);
                }
                dataAccessObject.setCurrentUsername(username);

                presenter.prepareSuccessView(new JoinSharedDocumentOutputData(
                        username, documentName, document.getContents()));
            }
        }
    }
}
