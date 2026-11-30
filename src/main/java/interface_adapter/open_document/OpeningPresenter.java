package interface_adapter.open_document;

import interface_adapter.ViewManagerModel;
import use_case.open_document.OpeningOutputBoundary;
import use_case.open_document.OpeningOutputData;

import java.util.List;

/**
 * The Presenter for the creating a document use case.
 */
public class OpeningPresenter implements OpeningOutputBoundary {

    private final OpeningViewModel openingViewModel;
    private final ViewManagerModel viewManagerModel;

    public OpeningPresenter(ViewManagerModel viewManagerModel,
                            OpeningViewModel openingViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.openingViewModel = openingViewModel;
    }

    @Override
    public void prepareSuccessView(OpeningOutputData openingOutputData) {
        // On success, switch to the open document view.
        final OpenDocumentState openDocumentState = openingViewModel.getState();
        openDocumentState.setName(openingOutputData.getDocument().getName());
        openingViewModel.notifyStateChanged();

        viewManagerModel.setState(OpeningViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final OpenDocumentState openDocumentState = openingViewModel.getState();
        openDocumentState.setError(error);
        openingViewModel.notifyStateChanged();
    }

    @Override
    public void switchToOpenDocumentView() {
        viewManagerModel.setState(OpeningViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareAccessibleDocumentsView(List<String> documentNames) {
        openingViewModel.setAccessibleDocumentNames(documentNames);
    }
}