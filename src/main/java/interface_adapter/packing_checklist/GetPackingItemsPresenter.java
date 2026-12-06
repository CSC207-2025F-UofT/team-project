package interface_adapter.packing_checklist;

import use_case.packing_checklist.GetPackingItemsOutputBoundary;
import use_case.packing_checklist.GetPackingItemsOutputData;

import java.util.Collections;

public class GetPackingItemsPresenter
        implements GetPackingItemsOutputBoundary {

    private final PackingChecklistViewModel viewModel;

    public GetPackingItemsPresenter(
            PackingChecklistViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            GetPackingItemsOutputData outputData) {

        viewModel.setItems(outputData.getItems());
        viewModel.setError("");
        viewModel.setSuccessMessage("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setItems(Collections.emptyList());
        viewModel.setError(errorMessage);
        viewModel.setSuccessMessage("");
        viewModel.firePropertyChanged();
    }
}
