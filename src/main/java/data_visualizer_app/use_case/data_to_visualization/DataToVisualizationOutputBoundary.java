package data_visualizer_app.use_case.data_to_visualization;

public interface DataToVisualizationOutputBoundary {

    void prepareSuccessView(DataToVisualizationOutputData outputData);

    void prepareFailView(String errorMessage);

    void prepareSwitchToCustomizeView();

    void prepareSwitchToFilterView();
}
