package interface_adapter.view_saved_papers;

import use_case.view_saved_papers.ViewSavedPapersOutputBoundary;
import use_case.view_saved_papers.ViewSavedPapersOutputData;

public class ViewSavedPapersPresenter implements ViewSavedPapersOutputBoundary {
    private final ViewSavedPapersViewModel viewModel;

    public ViewSavedPapersPresenter(ViewSavedPapersViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewSavedPapersOutputData outputData) {
        final ViewSavedPapersState state = viewModel.getState();
        state.setSavedUrls(outputData.getSavedUrls());
        state.setMessage(outputData.getSavedUrls().isEmpty() ? "No saved papers yet." : "");
        viewModel.notifyStateChanged();
    }
}
