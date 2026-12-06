package use_case.save_document;

import entity.Document;

public class SavingInteractor implements SavingInputBoundary {
    private final SavingDataAccessInterface fileDataAccessObject;
    private final SavingOutputBoundary presenter;

    public SavingInteractor(SavingDataAccessInterface fileDataAccessInterface,
                            SavingOutputBoundary savingOutputBoundary) {
        this.fileDataAccessObject = fileDataAccessInterface;
        this.presenter = savingOutputBoundary;
    }

    @Override
    public void execute(SavingInputData savingInputData) {
        Document document = fileDataAccessObject.get(savingInputData.getDocumentName());
        document.setContents(savingInputData.getContents());
        fileDataAccessObject.save(document);
        presenter.prepareSuccessView(new SavingOutputData(document));
    }
}
