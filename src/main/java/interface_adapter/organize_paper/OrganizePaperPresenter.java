package interface_adapter.organize_paper;

import use_case.organize_paper.OrganizePaperOutputBoundary;
import use_case.organize_paper.OrganizePaperOutputData;

public class OrganizePaperPresenter implements OrganizePaperOutputBoundary {
    private final OrganizePaperViewModel viewModel;

    public OrganizePaperPresenter(OrganizePaperViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareLibraryView(OrganizePaperOutputData data) {
        updateState(data, "");
    }

    @Override
    public void prepareSuccessView(OrganizePaperOutputData data) {
        updateState(data, "Gene tags added to this paper.");
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.getState().setMessage(message);
        viewModel.notifyStateChanged();
    }

    private void updateState(OrganizePaperOutputData data, String message) {
        final OrganizePaperState state = viewModel.getState();
        state.setPaperTags(data.getPaperTags());
        state.setGeneNames(data.getGeneNames());
        state.setMessage(message);
        viewModel.notifyStateChanged();
    }
}
