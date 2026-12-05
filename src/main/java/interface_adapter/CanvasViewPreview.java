package interface_adapter;

import data_access.ColorApiDataAccessObject;
import data_access.ImageDataAccessObject;
import data_access.InMemoryProjectDataAccessObject;
import data_access.SavedProjectsDataAccess;
import data_access.SearchForImageDataAccessObject;
import entity.Project;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.colour_palette.ColourPaletteViewModel;
import interface_adapter.colour_palette.GeneratePaletteController;
import interface_adapter.colour_palette.GeneratePalettePresenter;
import interface_adapter.colour_palette.SavePaletteController;
import interface_adapter.colour_palette.SavePalettePresenter;
import interface_adapter.draw_shape.DrawShapeController;
import interface_adapter.draw_shape.DrawShapePresenter;
import interface_adapter.draw_shape.DrawShapeViewModel;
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
import interface_adapter.manage_layers.ManageLayersController;
import interface_adapter.manage_layers.ManageLayersPresenter;
import interface_adapter.move_shape.MoveShapeController;
import interface_adapter.move_shape.MoveShapePresenter;
import interface_adapter.move_stroke.MoveStrokeController;
import interface_adapter.move_stroke.MoveStrokePresenter;
import use_case.draw_shape.DrawShapeInputBoundary;
import use_case.draw_shape.DrawShapeInteractor;
import use_case.draw_shape.DrawShapeOutputBoundary;
import use_case.free_draw.FreeDrawInputBoundary;
import use_case.free_draw.FreeDrawInteractor;
import use_case.free_draw.FreeDrawOutputBoundary;
import use_case.generate_palette.GeneratePaletteInputBoundary;
import use_case.generate_palette.GeneratePaletteInteractor;
import use_case.generate_palette.GeneratePaletteOutputBoundary;
import use_case.import_image.ImportImageInputBoundary;
import use_case.import_image.ImportImageInteractor;
import use_case.import_image.ImportImageOutputBoundary;
import use_case.move_shape.MoveShapeInputBoundary;
import use_case.move_shape.MoveShapeInteractor;
import use_case.move_shape.MoveShapeOutputBoundary;
import use_case.move_stroke.MoveStrokeInputBoundary;
import use_case.move_stroke.MoveStrokeInteractor;
import use_case.move_stroke.MoveStrokeOutputBoundary;
import use_case.search_for_image.SearchForImageInteractor;
import use_case.undo_redo.EditHistory;
import use_case.undo_redo.UndoRedoInteractor;
import use_case.save_palette.SavePaletteInputBoundary;
import use_case.save_palette.SavePaletteInteractor;
import use_case.save_palette.SavePaletteOutputBoundary;
import use_case.manage_layers.ManageLayersInputBoundary;            // <- ADD
import use_case.manage_layers.ManageLayersInteractor;               // <- ADD
import use_case.manage_layers.ManageLayersOutputBoundary;           // <- ADD
import use_case.undo_redo.EditHistory;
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
 * Free Draw, Import Image, Generate Colour Palette and Save Colour Palette are tested here.
 * The palette is saved in the in-memory project.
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

            // Initialize Edit History and undo redo
            EditHistory editHistory = new EditHistory();
            UndoRedoPresenter undoRedoPresenter = new UndoRedoPresenter(viewModel);
            UndoRedoInteractor undoRedoInteractor = new UndoRedoInteractor(editHistory, undoRedoPresenter);
            UndoRedoController undoRedoController = new UndoRedoController(undoRedoInteractor);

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

            // Draw Shape
            DrawShapeViewModel drawShapeViewModel = new DrawShapeViewModel();
            DrawShapeOutputBoundary drawShapePresenter = new DrawShapePresenter(drawShapeViewModel);
            DrawShapeInputBoundary drawShapeInteractor =
                    new DrawShapeInteractor(projectDataAccessObject, drawShapePresenter);
            DrawShapeController drawShapeController = new DrawShapeController(drawShapeInteractor);

            // Move Shape (Select tool)
            MoveShapeOutputBoundary moveShapePresenter = new MoveShapePresenter(drawShapeViewModel);
            MoveShapeInputBoundary moveShapeInteractor =
                    new MoveShapeInteractor(projectDataAccessObject, moveShapePresenter);
            MoveShapeController moveShapeController = new MoveShapeController(moveShapeInteractor);

            // Move Stroke (Select tool)
            MoveStrokeOutputBoundary moveStrokePresenter = new MoveStrokePresenter(freeDrawViewModel);
            MoveStrokeInputBoundary moveStrokeInteractor =
                    new MoveStrokeInteractor(projectDataAccessObject, moveStrokePresenter);
            MoveStrokeController moveStrokeController = new MoveStrokeController(moveStrokeInteractor);
            // Search for image
            SearchForImageDataAccessObject searchDAO = new SearchForImageDataAccessObject();
            SearchForImageViewModel searchViewModel = new SearchForImageViewModel();
            SearchForImagePresenter presenter = new SearchForImagePresenter(searchViewModel);
            SearchForImageInteractor interactor = new SearchForImageInteractor(searchDAO, presenter);
            SearchForImageController searchController = new SearchForImageController(interactor);


            // Import Image
            ImportImageOutputBoundary importImagePresenter = new ImportImagePresenter(viewModel);
            ImageDataAccessObject imageDAO = new ImageDataAccessObject(Paths.get("local_data", "projects"));
            ImportImageInputBoundary importImageInteractor = new ImportImageInteractor(imageDAO, loadedProjects,
                    searchDAO, editHistory, importImagePresenter);
            ImportImageController importImageController = new ImportImageController(importImageInteractor);

// Generate Colour Palette
ColourPaletteViewModel colourPaletteViewModel = new ColourPaletteViewModel();
GeneratePaletteOutputBoundary generatePalettePresenter =
        new GeneratePalettePresenter(colourPaletteViewModel);
GeneratePaletteInputBoundary generatePaletteInteractor =
        new GeneratePaletteInteractor(new ColorApiDataAccessObject(), generatePalettePresenter);
GeneratePaletteController generatePaletteController =
        new GeneratePaletteController(generatePaletteInteractor);

// Save Palette
SavePaletteOutputBoundary savePalettePresenter =
        new SavePalettePresenter(colourPaletteViewModel);
SavePaletteInputBoundary savePaletteInteractor =
        new SavePaletteInteractor(projectDataAccessObject, savePalettePresenter);
SavePaletteController savePaletteController =
        new SavePaletteController(savePaletteInteractor);

// Manage Layers
ManageLayersOutputBoundary manageLayersPresenter =
        new ManageLayersPresenter(viewModel);
ManageLayersInputBoundary manageLayersInteractor =
        new ManageLayersInteractor(loadedProjects, editHistory, manageLayersPresenter);
ManageLayersController manageLayersController =
        new ManageLayersController(manageLayersInteractor);

            // Create the view
            CanvasView canvasView = new CanvasView(viewModel, freeDrawViewModel, drawShapeViewModel,
                    colourPaletteViewModel, searchViewModel);
            canvasView.setFreeDrawController(freeDrawController);
            canvasView.setDrawShapeController(drawShapeController);
            canvasView.setMoveShapeController(moveShapeController);
            canvasView.setMoveStrokeController(moveStrokeController);
            canvasView.setImportImageController(importImageController);
            canvasView.setGeneratePaletteController(generatePaletteController);
            canvasView.setSavePaletteController(savePaletteController);
            canvasView.setSaveProjectController(saveController);
            canvasView.setManageLayersController(manageLayersController);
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