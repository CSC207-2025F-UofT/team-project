package data_visualizer_app.interface_adapter.data_to_visualization;

import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationInputBoundary;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationInputData;

/**
 * Controller for the Data To Visualization Use Case.
 */
public class DataToVisualizationController {
    private final DataToVisualizationInputBoundary DataToVisualizationUseCaseInteractor;

    public DataToVisualizationController(DataToVisualizationInputBoundary DataToVisualizationUseCaseInteractor) {
        this.DataToVisualizationUseCaseInteractor = DataToVisualizationUseCaseInteractor;
    }


    public void execute(String xColumn, String yColumn){
        final DataToVisualizationInputData inputData = new DataToVisualizationInputData(xColumn, yColumn);
        DataToVisualizationUseCaseInteractor.execute(inputData);
    }
}
