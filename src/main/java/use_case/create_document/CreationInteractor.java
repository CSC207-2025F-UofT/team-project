package use_case.create_document;

import entity.User;
import entity.Document;

public class CreationInteractor implements CreationInputBoundary {
    private final CreationDataAccessInterface fileDataAccessObject;
    private final CreationOutputBoundary presenter;

    public CreationInteractor(CreationDataAccessInterface fileDataAccessInterface,
                              CreationOutputBoundary creationOutputBoundary) {
        this.fileDataAccessObject = fileDataAccessInterface;
        this.presenter = creationOutputBoundary;
    }

    @Override
    public void execute(CreationInputData creationInputData) {
        String documentName = creationInputData.getDocumentName();
        if (fileDataAccessObject.existsByName(documentName)) {
            presenter.prepareFailView("A document already exists with that name.");
        }
        else if ("".equals(documentName) || documentName.trim().isEmpty()) {
            presenter.prepareFailView("Document name cannot be empty.");
        }
        else {
            User creator = fileDataAccessObject.getUser(creationInputData.getCreatorName());
            final Document document = new Document(documentName, creator);
            fileDataAccessObject.save(document);
            creator.addDocumentCreated(document);

            final CreationOutputData outputData = new CreationOutputData(document);
            presenter.prepareSuccessView(outputData);
        }
    }

    @Override
    public void switchToNewDocumentView() {
        presenter.switchToNewDocumentView();
    }
}
