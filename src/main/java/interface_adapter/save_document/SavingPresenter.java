package interface_adapter.save_document;

import interface_adapter.ViewManagerModel;
import use_case.save_document.SavingOutputBoundary;
import use_case.save_document.SavingOutputData;

/**
 * The Presenter for the saving a document use case.
 */
public class SavingPresenter implements SavingOutputBoundary {

    private final SavingViewModel savingViewModel;
    private final ViewManagerModel viewManagerModel;

    public SavingPresenter(ViewManagerModel viewManagerModel,
                           SavingViewModel savingViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.savingViewModel = savingViewModel;
    }

    @Override
    public void prepareSuccessView(SavingOutputData savingOutputData) {
        // On success, switch to the save document view.
        final SaveDocumentState saveDocumentState = savingViewModel.getState();
        saveDocumentState.setName(savingOutputData.getDocument().getName());
        savingViewModel.notifyStateChanged();

        viewManagerModel.setState(SavingViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void switchToSaveDocumentView() {
        viewManagerModel.setState(SavingViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}