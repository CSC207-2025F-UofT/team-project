package interface_adapter.manage_layers;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.manage_layers.ManageLayersOutputBoundary;
import use_case.manage_layers.ManageLayersOutputData;

public class ManageLayersPresenter implements ManageLayersOutputBoundary {

    private final CanvasViewModel canvasViewModel;

    public ManageLayersPresenter(CanvasViewModel canvasViewModel) {
        this.canvasViewModel = canvasViewModel;
    }

    @Override
    public void prepareSuccessView(ManageLayersOutputData outputData) {
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.setCanvas(outputData.getUpdatedCanvas());
        canvasState.setErrorMessage("");
        canvasViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.setErrorMessage(errorMessage);
        canvasViewModel.notifyStateChanged();
    }
}