package interface_adapter.manage_layers;

import interface_adapter.CanvasState;
import interface_adapter.CanvasViewModel;
import use_case.manage_layers.ManageLayersOutputBoundary;
import use_case.manage_layers.ManageLayersOutputData;

public class ManageLayersPresenter implements ManageLayersOutputBoundary {
    private final CanvasViewModel viewModel;
    public ManageLayersPresenter(CanvasViewModel viewModel) { this.viewModel = viewModel; }

    @Override
    public void prepareSuccessView(ManageLayersOutputData out) {
        CanvasState state = viewModel.getState();
        state.setCanvas(out.getCanvas());                  // ASSUMPTION: setter name
        state.setSelectedLayer(out.getSelectedLayer());    // ASSUMPTION: setter name
        state.setErrorMessage("");
        viewModel.notifyListeners();                       // ASSUMPTION: whatever ImportImagePresenter calls
    }

    @Override
    public void prepareFailView(String error) {
        CanvasState state = viewModel.getState();
        state.setErrorMessage(error);
        viewModel.notifyListeners();
    }
}
