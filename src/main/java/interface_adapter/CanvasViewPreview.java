package interface_adapter;

import data_access.ImageDataAccessObject;
import data_access.InMemoryProjectDataAccessObject;
import data_access.SavedProjectsDataAccess;
import entity.Project;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.free_draw.FreeDrawController;
import interface_adapter.free_draw.FreeDrawPresenter;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.import_image.ImportImageController;
import interface_adapter.import_image.ImportImagePresenter;
import use_case.free_draw.FreeDrawInputBoundary;
import use_case.free_draw.FreeDrawInteractor;
import use_case.free_draw.FreeDrawOutputBoundary;
import use_case.import_image.ImportImageInputBoundary;
import use_case.import_image.ImportImageInteractor;
import use_case.import_image.ImportImageOutputBoundary;
import view.CanvasView;
import data_access.SaveProjectDataAccess;
import interface_adapter.save_project.SaveProjectController;
import interface_adapter.save_project.SaveProjectPresenter;
import use_case.save_project.SaveProjectInteractor;
import use_case.free_draw.FreeDrawOutputData;
import use_case.import_image.ImportImageOutputData;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Paths;

/**
 * Temporary class to see how the canvas view looks.
 * Wires up Free Draw and Import Image so both can be tried out.
 */
public class CanvasViewPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // An empty project: the first stroke after clicking Draw creates a drawing layer
            Project project = new Project("My Drawing");
            SavedProjectsDataAccess loadedProjects =
                    new SavedProjectsDataAccess();
            loadedProjects.saveProject(project);

            SaveProjectDataAccess saveDataAccess =
                    new SaveProjectDataAccess(loadedProjects);

            // Create a dummy ViewModel
            CanvasViewModel viewModel = new CanvasViewModel();
            CanvasState canvasState = viewModel.getState();
            canvasState.setProjectId(project.getId());
            canvasState.setTitle(project.getName());
            canvasState.setCanvasWidth(800);
            canvasState.setCanvasHeight(600);
            canvasState.setCanvasColour(Color.WHITE);

            // Free Draw
            InMemoryProjectDataAccessObject projectDataAccessObject = new InMemoryProjectDataAccessObject();
            projectDataAccessObject.setCurrentProject(project);

            FreeDrawViewModel freeDrawViewModel = new FreeDrawViewModel();
            FreeDrawOutputBoundary freeDrawPresenter =
                    new FreeDrawPresenter(freeDrawViewModel) {
                        @Override
                        public void prepareSuccessView(
                                FreeDrawOutputData outputData) {
                            saveDataAccess.markDirty(project.getId());
                            super.prepareSuccessView(outputData);
                        }
                    };

            FreeDrawInputBoundary freeDrawInteractor =
                    new FreeDrawInteractor(projectDataAccessObject, freeDrawPresenter);
            FreeDrawController freeDrawController = new FreeDrawController(freeDrawInteractor);

            SaveProjectPresenter savePresenter =
                    new SaveProjectPresenter(viewModel);

            SaveProjectInteractor saveInteractor =
                    new SaveProjectInteractor(
                            saveDataAccess, savePresenter
                    );

            SaveProjectController saveController =
                    new SaveProjectController(saveInteractor);

            ImportImageOutputBoundary importImagePresenter =
                    new ImportImagePresenter(viewModel) {
                        @Override
                        public void prepareSuccessView(
                                ImportImageOutputData outputData) {
                            saveDataAccess.markDirty(project.getId());
                            super.prepareSuccessView(outputData);
                        }
                    };

            ImportImageInputBoundary importImageInteractor = new ImportImageInteractor(
                    new ImageDataAccessObject(Paths.get("local_data", "projects")), loadedProjects,
                    importImagePresenter);
            ImportImageController importImageController = new ImportImageController(importImageInteractor);

            // Create the view
            CanvasView canvasView = new CanvasView(viewModel, freeDrawViewModel);
            canvasView.setFreeDrawController(freeDrawController);
            canvasView.setImportImageController(importImageController);
            canvasView.setSaveProjectController(saveController);

            JFrame frame = new JFrame("Canvas Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 800);
            frame.setLocationRelativeTo(null);
            frame.add(canvasView);
            frame.setVisible(true);
        });
    }
}
