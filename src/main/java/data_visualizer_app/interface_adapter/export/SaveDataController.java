package data_visualizer_app.interface_adapter.export;

import data_visualizer_app.use_case.export.ExportData;
import data_visualizer_app.use_case.export.ExportType;
import data_visualizer_app.use_case.export.SaveDataInputBoundary;
import data_visualizer_app.use_case.export.SaveDataInputData;

import java.awt.image.BufferedImage;

/**
 * Controller for the Export use case.
 * Receives UI inputs and sends them to the Interactor.
 */
public class SaveDataController {

    /** The input boundary of the export use case. */
    private final SaveDataInputBoundary saveDataUseCaseInteractor;

    /**
     * Constructs the controller.
     *
     * @param saveDataUseCaseInteractor the use case input boundary
     */
    public SaveDataController(SaveDataInputBoundary
                                      saveDataUseCaseInteractor) {
        this.saveDataUseCaseInteractor = saveDataUseCaseInteractor;
    }

    /**
     * Executes the export process with the given UI inputs.
     *
     * @param exportData the pure data container
     * @param filePath   the target save path
     * @param chartImage the chart image
     * @param exportType the export format
     */
    public void execute(ExportData exportData, String filePath,
                        BufferedImage chartImage, ExportType exportType) {
        final SaveDataInputData saveDataInputData = new SaveDataInputData(exportData, filePath,
                chartImage, exportType);
        saveDataUseCaseInteractor.execute(saveDataInputData);
    }
}
