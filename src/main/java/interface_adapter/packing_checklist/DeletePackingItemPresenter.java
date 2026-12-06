package interface_adapter.packing_checklist;

import use_case.packing_checklist.DeletePackingItemOutputBoundary;

public class DeletePackingItemPresenter
        implements DeletePackingItemOutputBoundary {

    private final PackingChecklistViewModel viewModel;

    public DeletePackingItemPresenter(
            PackingChecklistViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(String message) {
        viewModel.setError("");
        viewModel.setSuccessMessage(message);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setSuccessMessage("");
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
