package use_case.export_project;

import entity.Project;
import use_case.LoadedProjectDataAccessInterface;

import java.awt.image.BufferedImage;
import java.io.IOException;

public class ExportProjectInteractor implements ExportProjectInputBoundary {
    private final ExportProjectDataAccessInterface exportDataAccessObject;
    private final LoadedProjectDataAccessInterface loadedProjectDataAccessObject;
    private final ExportProjectOutputBoundary presenter;
    private final CanvasRenderer renderer = new CanvasRenderer();

    public ExportProjectInteractor(ExportProjectDataAccessInterface exportDataAccessObject,
                                   LoadedProjectDataAccessInterface loadedProjectDataAccessObject,
                                   ExportProjectOutputBoundary presenter) {
        this.exportDataAccessObject = exportDataAccessObject;
        this.loadedProjectDataAccessObject = loadedProjectDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ExportProjectInputData inputData) {
        Project project = loadedProjectDataAccessObject.getProject(inputData.getProjectID());
        if (project == null) {
            presenter.prepareFailView("No open project to export.");
            return;
        }
        try {
            BufferedImage image = renderer.render(project.getCanvas());
            exportDataAccessObject.savePng(image, inputData.getDestination());
            presenter.prepareSuccessView(
                    new ExportProjectOutputData(inputData.getDestination().getPath()));
        } catch (IOException e) {
            presenter.prepareFailView("Failed to save the PNG file.");
        }
    }
}