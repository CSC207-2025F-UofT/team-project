package interface_adapter.packing_checklist;

import use_case.packing_checklist.CreatePackingItemOutputBoundary;
import use_case.packing_checklist.CreatePackingItemOutputData;

public class CreatePackingItemPresenter
        implements CreatePackingItemOutputBoundary {

    private final PackingChecklistViewModel viewModel;

    public CreatePackingItemPresenter(
            PackingChecklistViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            CreatePackingItemOutputData outputData) {

        viewModel.setError("");
        viewModel.setSuccessMessage(
                outputData.getName() + " added successfully!");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setSuccessMessage("");
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
