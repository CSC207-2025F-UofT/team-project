package interface_adapter.create_document;

import interface_adapter.ViewManagerModel;
import interface_adapter.open_document.OpeningViewModel;
import interface_adapter.editor.EditorViewModel;
import use_case.create_document.CreationOutputBoundary;
import use_case.create_document.CreationOutputData;

/**
 * The Presenter for the creating a document use case.
 */
public class CreationPresenter implements CreationOutputBoundary {

    private final CreationViewModel creationViewModel;
    private final OpeningViewModel openingViewModel;
    private final ViewManagerModel viewManagerModel;

    public CreationPresenter(ViewManagerModel viewManagerModel,
                           CreationViewModel creationViewModel,
                           OpeningViewModel openingViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.creationViewModel = creationViewModel;
        this.openingViewModel = openingViewModel;
    }

    @Override
    public void prepareSuccessView(CreationOutputData creationOutputData) {
        // On success, switch to the new document view.
        String documentName = creationOutputData.getDocument().getName();
        openingViewModel.addAccessibleDocumentName(documentName);
        openingViewModel.setCurrentDocument(documentName, "");

        viewManagerModel.setState(EditorViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final NewDocumentState newDocumentState = creationViewModel.getState();
        newDocumentState.setNameError(error);
        creationViewModel.notifyStateChanged();
    }

    @Override
    public void switchToNewDocumentView() {
        viewManagerModel.setState(NewDocumentViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}