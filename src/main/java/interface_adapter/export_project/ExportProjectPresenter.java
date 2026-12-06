package interface_adapter.export_project;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.export_project.ExportProjectOutputBoundary;
import use_case.export_project.ExportProjectOutputData;

public class ExportProjectPresenter implements ExportProjectOutputBoundary {

    private final CanvasViewModel canvasViewModel;

    public ExportProjectPresenter(CanvasViewModel canvasViewModel) {
        this.canvasViewModel = canvasViewModel;
    }

    @Override
    public void prepareSuccessView(ExportProjectOutputData outputData) {
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.setErrorMessage("");
        canvasState.setExportMessage("Exported to " + outputData.getExportedPath());
        canvasViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.setExportMessage("");
        canvasState.setErrorMessage(errorMessage);
        canvasViewModel.notifyStateChanged();
    }
}
