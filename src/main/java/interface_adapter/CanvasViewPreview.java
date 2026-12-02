package interface_adapter;

import data_access.ImageDataAccessObject;
import data_access.InMemoryProjectDataAccessObject;
import data_access.SavedProjectsDataAccess;
import data_access.SearchForImageDataAccessObject;
import entity.Project;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.free_draw.FreeDrawController;
import interface_adapter.free_draw.FreeDrawPresenter;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.import_image.ImportImageController;
import interface_adapter.import_image.ImportImagePresenter;
import interface_adapter.search_for_image.SearchForImageController;
import interface_adapter.search_for_image.SearchForImagePresenter;
import interface_adapter.search_for_image.SearchForImageViewModel;
import interface_adapter.undo_redo.UndoRedoController;
import interface_adapter.undo_redo.UndoRedoPresenter;
import use_case.free_draw.FreeDrawInputBoundary;
import use_case.free_draw.FreeDrawInteractor;
import use_case.free_draw.FreeDrawOutputBoundary;
import use_case.import_image.ImportImageInputBoundary;
import use_case.import_image.ImportImageInteractor;
import use_case.import_image.ImportImageOutputBoundary;
import use_case.search_for_image.SearchForImageInteractor;
import use_case.undo_redo.EditHistory;
import use_case.undo_redo.UndoRedoInteractor;
import view.CanvasView;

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

            // Create a dummy ViewModel
            CanvasViewModel viewModel = new CanvasViewModel();
            CanvasState canvasState = viewModel.getState();
            canvasState.setProjectId(project.getId());
            canvasState.setTitle(project.getName());
            canvasState.setCanvasWidth(800);
            canvasState.setCanvasHeight(600);
            canvasState.setCanvasColour(Color.WHITE);

            // Initialize Edit History and undo redo
            EditHistory editHistory = new EditHistory();
            UndoRedoPresenter undoRedoPresenter = new UndoRedoPresenter(viewModel);
            UndoRedoInteractor undoRedoInteractor = new UndoRedoInteractor(editHistory, undoRedoPresenter);
            UndoRedoController undoRedoController = new UndoRedoController(undoRedoInteractor);

            // Free Draw
            InMemoryProjectDataAccessObject projectDataAccessObject = new InMemoryProjectDataAccessObject();
            projectDataAccessObject.setCurrentProject(project);

            FreeDrawViewModel freeDrawViewModel = new FreeDrawViewModel();
            FreeDrawOutputBoundary freeDrawPresenter = new FreeDrawPresenter(freeDrawViewModel);
            FreeDrawInputBoundary freeDrawInteractor =
                    new FreeDrawInteractor(projectDataAccessObject, freeDrawPresenter);
            FreeDrawController freeDrawController = new FreeDrawController(freeDrawInteractor);

            // Search for image
            SearchForImageDataAccessObject searchDAO = new SearchForImageDataAccessObject();
            SearchForImageViewModel searchViewModel = new SearchForImageViewModel();
            SearchForImagePresenter presenter = new SearchForImagePresenter(searchViewModel);
            SearchForImageInteractor interactor = new SearchForImageInteractor(searchDAO, presenter);
            SearchForImageController searchController = new SearchForImageController(interactor);


            // Import Image
            SavedProjectsDataAccess loadedProjects = new SavedProjectsDataAccess();
            loadedProjects.saveProject(project);
            ImportImageOutputBoundary importImagePresenter = new ImportImagePresenter(viewModel);
            ImageDataAccessObject imageDAO = new ImageDataAccessObject(Paths.get("local_data", "projects"));
            ImportImageInputBoundary importImageInteractor = new ImportImageInteractor(imageDAO, loadedProjects,
                    searchDAO, editHistory, importImagePresenter);
            ImportImageController importImageController = new ImportImageController(importImageInteractor);


            // Create the view
            CanvasView canvasView = new CanvasView(viewModel, freeDrawViewModel, searchViewModel);
            canvasView.setFreeDrawController(freeDrawController);
            canvasView.setImportImageController(importImageController);
            canvasView.setSearchForImageController(searchController);
            canvasView.setUndoRedoController(undoRedoController);

            JFrame frame = new JFrame("Canvas Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 800);
            frame.setLocationRelativeTo(null);
            frame.add(canvasView);
            frame.setVisible(true);
        });
    }
}
