package data_visualizer_app.interface_adapter.data_to_visualization;

import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationInputBoundary;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationInputData;

/**
 * Controller for the Data To Visualization Use Case.
 */
public class DataToVisualizationController {
    private final DataToVisualizationInputBoundary dataToVisualizationUseCaseInteractor;

    public DataToVisualizationController(DataToVisualizationInputBoundary dataToVisualizationUseCaseInteractor) {
        this.dataToVisualizationUseCaseInteractor = dataToVisualizationUseCaseInteractor;
    }

    /**
     * Plots yColumn against xColumn, coloured by categoryColumn. Blank values use the defaults.
     */
    public void execute(String xColumn, String yColumn, String categoryColumn) {
        final DataToVisualizationInputData inputData =
                new DataToVisualizationInputData(xColumn, yColumn, categoryColumn);
        dataToVisualizationUseCaseInteractor.execute(inputData);
    }

    public void switchToCustomizeView() {
        dataToVisualizationUseCaseInteractor.switchToCustomizeView();
    }

    public void switchToFilterView() {
        dataToVisualizationUseCaseInteractor.switchToFilterView();
    }
}
