package interface_adapter.save_project;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.save_project.SaveProjectOutputBoundary;
import use_case.save_project.SaveProjectOutputData;

public class SaveProjectPresenter
        implements SaveProjectOutputBoundary {

    private final CanvasViewModel viewModel;

    public SaveProjectPresenter(CanvasViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            SaveProjectOutputData outputData) {
        CanvasState state = viewModel.getState();

        state.setErrorMessage("");
        state.setSaveMessage(
                outputData.isSaved()
                        ? "Project saved."
                        : "No unsaved changes."
        );

        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        CanvasState state = viewModel.getState();

        state.setSaveMessage("");
        state.setErrorMessage(errorMessage);

        viewModel.notifyStateChanged();
    }
}
