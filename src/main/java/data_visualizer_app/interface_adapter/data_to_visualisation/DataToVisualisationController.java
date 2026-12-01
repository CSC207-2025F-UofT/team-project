package data_visualizer_app.interface_adapter.data_to_visualisation;

import data_visualizer_app.use_case.data_to_visualization.DataToVisualisationInputBoundary;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualisationInputData;

/**
 * Controller for the Data To Visualisation Use Case.
 */
public class DataToVisualisationController {
    private final DataToVisualisationInputBoundary DataToVisualizationUseCaseInteractor;

    public DataToVisualisationController(DataToVisualisationInputBoundary DataToVisualizationUseCaseInteractor) {
        this.DataToVisualizationUseCaseInteractor = DataToVisualizationUseCaseInteractor;
    }


    public void execute(String xColumn, String yColumn){
        final DataToVisualisationInputData inputData = new DataToVisualisationInputData(xColumn, yColumn);
        DataToVisualizationUseCaseInteractor.execute(inputData);
    }
}
