package use_case.save_document;

import entity.Document;
import entity.User;

import java.util.List;

public class SavingInteractor implements SavingInputBoundary {
    private final SavingDataAccessInterface fileDataAccessObject;
    private final SavingOutputBoundary userPresenter;

    public SavingInteractor(SavingDataAccessInterface fileDataAccessInterface,
                            SavingOutputBoundary savingOutputBoundary) {
        this.fileDataAccessObject = fileDataAccessInterface;
        this.userPresenter = savingOutputBoundary;
    }

    @Override
    public void execute(SavingInputData savingInputData) {
        Document document = fileDataAccessObject.get(savingInputData.getDocumentName());
        document.setContents(savingInputData.getContents());
        fileDataAccessObject.save(document);
        userPresenter.prepareSuccessView(new SavingOutputData(document));
    }
}
