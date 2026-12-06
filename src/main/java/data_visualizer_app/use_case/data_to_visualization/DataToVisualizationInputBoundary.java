package data_visualizer_app.use_case.data_to_visualization;

public interface DataToVisualizationInputBoundary {

    void execute(DataToVisualizationInputData inputData);

    void switchToCustomizeView();

    void switchToFilterView();
}
