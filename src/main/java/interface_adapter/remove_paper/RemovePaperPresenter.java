package interface_adapter.remove_paper;

import use_case.remove_paper.RemovePaperOutputBoundary;

public class RemovePaperPresenter implements RemovePaperOutputBoundary {
    private final RemovePaperViewModel viewModel;

    public RemovePaperPresenter(RemovePaperViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("Paper removed successfully.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
