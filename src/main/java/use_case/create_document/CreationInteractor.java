package use_case.create_document;

import entity.User;
import entity.Document;

public class CreationInteractor implements CreationInputBoundary {
    private final CreationDataAccessInterface fileDataAccessObject;
    private final CreationOutputBoundary userPresenter;

    public CreationInteractor(CreationDataAccessInterface fileDataAccessInterface,
                              CreationOutputBoundary creationOutputBoundary) {
        this.fileDataAccessObject = fileDataAccessInterface;
        this.userPresenter = creationOutputBoundary;
    }

    @Override
    public void execute(CreationInputData creationInputData) {
        if (fileDataAccessObject.existsByName(creationInputData.getDocumentName())) {
            userPresenter.prepareFailView("A document already exists with that name.");
        }
        else if ("".equals(creationInputData.getDocumentName())) {
            userPresenter.prepareFailView("Document name cannot be empty.");
        }
        else {
            User creator = fileDataAccessObject.getUser(creationInputData.getCreatorName());
            final Document document = new Document(creationInputData.getDocumentName(), creator);
            fileDataAccessObject.save(document);
            creator.addDocumentCreated(document);

            final CreationOutputData outputData = new CreationOutputData(document);
            userPresenter.prepareSuccessView(outputData);
        }
    }

    @Override
    public void switchToNewDocumentView() {
        userPresenter.switchToNewDocumentView();
    }
}
