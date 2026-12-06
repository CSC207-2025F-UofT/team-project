package use_case.open_document;

import entity.Document;
import entity.User;

import java.util.List;

public class OpeningInteractor implements OpeningInputBoundary {
    private final OpeningDataAccessInterface fileDataAccessInterface;
    private final OpeningOutputBoundary presenter;

    public OpeningInteractor(OpeningDataAccessInterface fileDataAccessInterface,
                             OpeningOutputBoundary openingOutputBoundary) {
        this.fileDataAccessInterface = fileDataAccessInterface;
        this.presenter = openingOutputBoundary;
    }

    @Override
    public void execute(OpeningInputData openingInputData) {
        String docName = openingInputData.getDocumentName();
        String accessorName = openingInputData.getAccessorName();
        if (!fileDataAccessInterface.existsByName(docName)) {
            presenter.prepareFailView("No document with that name exists.");
        }
        else if (!fileDataAccessInterface.userExistsByName(accessorName)) {
            presenter.prepareFailView("No user with that name exists.");
        }
        else if (!fileDataAccessInterface.get(docName).getCreator().getName().equals(accessorName) &&
                !fileDataAccessInterface.get(docName).getAccessedBy().
                        contains(fileDataAccessInterface.getUser(accessorName))) {
            presenter.prepareFailView("User does not have access to that document.");
        }
        else {
            final OpeningOutputData outputData = new OpeningOutputData(fileDataAccessInterface.get(docName));
            presenter.prepareSuccessView(outputData);
        }
    }

    @Override
    public void loadAccessibleDocuments(String username) {
        List<String> documentNames =
                fileDataAccessInterface.getAccessibleDocumentNames(username);

        presenter.prepareAccessibleDocumentsView(documentNames);
    }
}
