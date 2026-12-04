package data_visualizer_app.interface_adapter.data_to_visualization;

import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationOutputBoundary;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationOutputData;

/**
 * Puts the points from the interactor into the view model for the view to draw.
 */
public class DataToVisualizationPresenter implements DataToVisualizationOutputBoundary {
    private final DataToVisualizationViewModel viewModel;

    public DataToVisualizationPresenter(DataToVisualizationViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(DataToVisualizationOutputData outputData) {
        final DataToVisualizationState state = new DataToVisualizationState();
        state.setXLabel(outputData.getXLabel());
        state.setYLabel(outputData.getYLabel());
        state.setPoints(outputData.getPoints());
        state.setErrorMessage(null);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final DataToVisualizationState state = viewModel.getState();
        state.setErrorMessage(errorMessage);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
