package data_visualizer_app.interface_adapter.data_to_visualisation;


/**
 * Controller for the Change Password Use Case.
 */
public class DataToVisualisationController {
    private final DataToVisuallizationInputBoundary DataToVisualizationUseCaseInteractor;

    public DataToVisualisationController(DataToVisuallizationInputBoundary DataToVisualizationUseCaseInteractor) {
        this.DataToVisualizationUseCaseInteractor = DataToVisualizationUseCaseInteractor;
    }
}