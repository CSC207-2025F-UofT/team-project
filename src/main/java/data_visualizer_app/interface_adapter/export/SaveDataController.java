package data_visualizer_app.interface_adapter.export;
import data_visualizer_app.use_case.export.ExportData;
import data_visualizer_app.use_case.export.ExportType;
import data_visualizer_app.use_case.export.SaveDataInputBoundary;
import data_visualizer_app.use_case.export.SaveDataInputData;

import java.awt.image.BufferedImage;
import java.util.List;

public class SaveDataController {
    private final SaveDataInputBoundary saveDataUseCaseInteractor;

    public SaveDataController(SaveDataInputBoundary saveDataUseCaseInteractor) {
        this.saveDataUseCaseInteractor = saveDataUseCaseInteractor;
    }

    public void execute(ExportData exportData, String filePath, BufferedImage chartImage, ExportType exportType) {
        final SaveDataInputData saveDataInputData = new SaveDataInputData(exportData, filePath,  chartImage, exportType);
        saveDataUseCaseInteractor.excute(saveDataInputData);
    }
}
