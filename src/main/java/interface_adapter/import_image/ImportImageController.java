package interface_adapter.import_image;

import use_case.import_image.ImportImageInputBoundary;
import use_case.import_image.ImportImageInputData;
import use_case.import_image.ImportOnlineImageInputData;

import java.io.File;

public class ImportImageController {

    // Add more input boundaries (corresponding to other use cases) as needed
    private final ImportImageInputBoundary importImageUseCaseInteractor;

    // Add more parameters as needed
    public ImportImageController(ImportImageInputBoundary importImageUseCaseInteractor) {
        this.importImageUseCaseInteractor = importImageUseCaseInteractor;
    }

    public void execute(File selectedFile, String currentProjectId) {
        ImportImageInputData inputData = new ImportImageInputData(selectedFile, currentProjectId);
        importImageUseCaseInteractor.execute(inputData);
    }

    public void execute(String photoId, String currentProjectId) {
        ImportOnlineImageInputData inputData = new ImportOnlineImageInputData(photoId, currentProjectId);
        importImageUseCaseInteractor.execute(inputData);
    }
}
