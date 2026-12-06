package interface_adapter.export_project;

import use_case.export_project.ExportProjectInputBoundary;
import use_case.export_project.ExportProjectInputData;

import java.io.File;

public class ExportProjectController {

    private final ExportProjectInputBoundary exportProjectUseCaseInteractor;

    public ExportProjectController(ExportProjectInputBoundary exportProjectUseCaseInteractor) {
        this.exportProjectUseCaseInteractor = exportProjectUseCaseInteractor;
    }

    public void execute(String currentProjectId, File destination) {
        ExportProjectInputData inputData = new ExportProjectInputData(currentProjectId, destination);
        exportProjectUseCaseInteractor.execute(inputData);
    }
}