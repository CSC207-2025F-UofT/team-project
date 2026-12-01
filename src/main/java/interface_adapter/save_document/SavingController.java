package interface_adapter.save_document;

import entity.Document;
import use_case.save_document.SavingInputBoundary;
import use_case.save_document.SavingInputData;

/**
 * Controller for the saving a document use case.
 */
public class SavingController {

    private final SavingInputBoundary savingUseCaseInteractor;

    public SavingController(SavingInputBoundary savingUseCaseInteractor) {
        this.savingUseCaseInteractor = savingUseCaseInteractor;
    }

    /**
     * Executes the saving a document use case.
     * @param documentName the name of document to be saved
     * @param contents the contents of the document to be saved
     */
    public void execute(String documentName, String contents) {
        final SavingInputData savingInputData = new SavingInputData(documentName, contents);

        savingUseCaseInteractor.execute(savingInputData);
    }
}