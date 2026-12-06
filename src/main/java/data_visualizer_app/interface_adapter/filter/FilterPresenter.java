package data_visualizer_app.interface_adapter.filter;

import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationViewModel;
import data_visualizer_app.use_case.filter.ApplyOperationOutputBoundary;
import data_visualizer_app.use_case.filter.ApplyOperationOutputData;

public class FilterPresenter implements ApplyOperationOutputBoundary {
    private final FilterViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    public FilterPresenter(FilterViewModel viewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(ApplyOperationOutputData outputData) {
        viewModel.setState(new FilterState(
                outputData.getColumnNames(), outputData.getRows(), outputData.getMessage(), true));
    }

    /** Shows the error and keeps the data that is already displayed. */
    @Override
    public void prepareFailView(String errorMessage) {
        final FilterState current = viewModel.getState();
        viewModel.setState(new FilterState(
                current.getColumnNames(), current.getRows(), errorMessage, false));
    }

    @Override
    public void prepareSwitchToGraphView() {
        viewManagerModel.setState(DataToVisualizationViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
