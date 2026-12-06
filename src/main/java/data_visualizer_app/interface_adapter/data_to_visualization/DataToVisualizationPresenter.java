package data_visualizer_app.interface_adapter.data_to_visualization;

import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataViewModel;
import data_visualizer_app.interface_adapter.filter.FilterViewModel;
import data_visualizer_app.use_case.data_to_visualization.ChartSeriesData;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationOutputBoundary;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationOutputData;

/**
 * Puts the points from the interactor into the view model for the view to draw.
 */
public class DataToVisualizationPresenter implements DataToVisualizationOutputBoundary {
    private final DataToVisualizationViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    public DataToVisualizationPresenter(DataToVisualizationViewModel viewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(DataToVisualizationOutputData outputData) {
        final DataToVisualizationState state = new DataToVisualizationState();
        state.setXLabel(outputData.getXLabel());
        state.setYLabel(outputData.getYLabel());
        state.setCategoryColumn(outputData.getCategoryColumn());
        state.setColumnNames(outputData.getColumnNames());
        for (ChartSeriesData series : outputData.getSeries()) {
            state.addSeries(series.getName(), series.getPoints(), series.getColourHex(), series.getShapeName());
        }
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

    @Override
    public void prepareSwitchToCustomizeView() {
        viewManagerModel.setState(CustomizeDataViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareSwitchToFilterView() {
        viewManagerModel.setState(FilterViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
