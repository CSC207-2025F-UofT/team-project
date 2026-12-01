package use_case.open_document;

import entity.Document;
import entity.User;

public class OpeningInteractor implements OpeningInputBoundary {
    private final OpeningDataAccessInterface fileDataAccessInterface;
    private final OpeningOutputBoundary userPresenter;

    public OpeningInteractor(OpeningDataAccessInterface fileDataAccessInterface,
                             OpeningOutputBoundary openingOutputBoundary) {
        this.fileDataAccessInterface = fileDataAccessInterface;
        this.userPresenter = openingOutputBoundary;
    }

    @Override
    public void execute(OpeningInputData openingInputData) {
        String docName = openingInputData.getDocumentName();
        String accessorName = openingInputData.getAccessorName();
        if (!fileDataAccessInterface.existsByName(docName)) {
            userPresenter.prepareFailView("No document with that name exists.");
        }
        else if (!fileDataAccessInterface.userExistsByName(accessorName)) {
            userPresenter.prepareFailView("No user with that name exists.");
        }
        else if (!fileDataAccessInterface.get(docName).getCreator().getName().equals(accessorName) &&
                !fileDataAccessInterface.get(docName).getAccessedBy().
                        contains(fileDataAccessInterface.getUser(accessorName))) {
            userPresenter.prepareFailView("User does not have access to that document.");
        }
        else {
            final OpeningOutputData outputData = new OpeningOutputData(fileDataAccessInterface.get(docName));
            userPresenter.prepareSuccessView(outputData);
        }
    }
}
