//package interface_adapter;
//
//import data_access.ColorApiDataAccessObject;
//import data_access.ExportProjectDataAccessObject;
//import data_access.ImageDataAccessObject;
//import data_access.SavedProjectsDataAccess;
//import data_access.*;
//import entity.Project;
//import entity.User;
//import interface_adapter.canvas.CanvasState;
//import interface_adapter.canvas.CanvasViewModel;
//import interface_adapter.colour_palette.ColourPaletteViewModel;
//import interface_adapter.colour_palette.GeneratePaletteController;
//import interface_adapter.colour_palette.GeneratePalettePresenter;
//import interface_adapter.colour_palette.SavePaletteController;
//import interface_adapter.colour_palette.SavePalettePresenter;
//import interface_adapter.export_project.ExportProjectController;
//import interface_adapter.export_project.ExportProjectPresenter;
//import interface_adapter.draw_shape.DrawShapeController;
//import interface_adapter.draw_shape.DrawShapePresenter;
//import interface_adapter.draw_shape.DrawShapeViewModel;
//import interface_adapter.edit_image.EditImageController;
//import interface_adapter.edit_image.EditImagePresenter;
//import interface_adapter.free_draw.FreeDrawController;
//import interface_adapter.free_draw.FreeDrawPresenter;
//import interface_adapter.free_draw.FreeDrawViewModel;
//import interface_adapter.import_image.ImportImageController;
//import interface_adapter.import_image.ImportImagePresenter;
//import interface_adapter.publish_project.PublishProjectController;
//import interface_adapter.publish_project.PublishProjectPresenter;
//import interface_adapter.search_for_image.SearchForImageController;
//import interface_adapter.search_for_image.SearchForImagePresenter;
//import interface_adapter.search_for_image.SearchForImageViewModel;
//import interface_adapter.undo_redo.UndoRedoController;
//import interface_adapter.undo_redo.UndoRedoPresenter;
//import interface_adapter.manage_layers.ManageLayersController;
//import interface_adapter.manage_layers.ManageLayersPresenter;
//import use_case.export_project.ExportProjectInputBoundary;
//import use_case.export_project.ExportProjectInteractor;
//import use_case.export_project.ExportProjectOutputBoundary;
//import interface_adapter.move_shape.MoveShapeController;
//import interface_adapter.move_shape.MoveShapePresenter;
//import interface_adapter.move_stroke.MoveStrokeController;
//import interface_adapter.move_stroke.MoveStrokePresenter;
//import use_case.authentication.UserSession;
//import use_case.draw_shape.DrawShapeInputBoundary;
//import use_case.draw_shape.DrawShapeInteractor;
//import use_case.draw_shape.DrawShapeOutputBoundary;
//import use_case.edit_image.EditImageInputBoundary;
//import use_case.edit_image.EditImageInteractor;
//import use_case.edit_image.EditImageOutputBoundary;
//import use_case.free_draw.FreeDrawInputBoundary;
//import use_case.free_draw.FreeDrawInteractor;
//import use_case.free_draw.FreeDrawOutputBoundary;
//import use_case.generate_palette.GeneratePaletteInputBoundary;
//import use_case.generate_palette.GeneratePaletteInteractor;
//import use_case.generate_palette.GeneratePaletteOutputBoundary;
//import use_case.import_image.ImportImageInputBoundary;
//import use_case.import_image.ImportImageInteractor;
//import use_case.import_image.ImportImageOutputBoundary;
//import use_case.publish_project.PublishProjectInputBoundary;
//import use_case.publish_project.PublishProjectInteractor;
//import use_case.publish_project.PublishProjectOutputBoundary;
//import use_case.search_for_image.SearchForImageInteractor;
//import use_case.undo_redo.EditHistory;
//import use_case.undo_redo.UndoRedoInteractor;
//import use_case.manage_layers.ManageLayersInputBoundary;
//import use_case.manage_layers.ManageLayersInteractor;
//import use_case.manage_layers.ManageLayersOutputBoundary;
//import use_case.move_shape.MoveShapeInputBoundary;
//import use_case.move_shape.MoveShapeInteractor;
//import use_case.move_shape.MoveShapeOutputBoundary;
//import use_case.move_stroke.MoveStrokeInputBoundary;
//import use_case.move_stroke.MoveStrokeInteractor;
//import use_case.move_stroke.MoveStrokeOutputBoundary;
//import use_case.save_palette.SavePaletteInputBoundary;
//import use_case.save_palette.SavePaletteInteractor;
//import use_case.save_palette.SavePaletteOutputBoundary;
//import view.CanvasView;
//import use_case.manage_layers.ManageLayersOutputData;
//
//import javax.swing.*;
//import java.awt.*;
//import java.nio.file.Paths;
//
///**
// * Temporary class to see how the canvas view looks.
// * Free Draw, Draw Shape, Move Shape, Move Stroke, Import Image, Search for Image,
// * Generate/Save Colour Palette, Manage Layers, Publish Project and Undo/Redo are tested here.
// * The palette is saved in the in-memory project.
// */
//public class CanvasViewPreview {
//
//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(() -> {
//
//            // An empty project: the first stroke after clicking Draw creates a drawing layer
//            Project project = new Project("My Drawing");
//
//            // Create a dummy ViewModel
//            ViewManagerModel viewManagerModel = new ViewManagerModel();
//            CanvasViewModel viewModel = new CanvasViewModel();
//            CanvasState canvasState = viewModel.getState();
//            canvasState.setProjectId(project.getId());
//            canvasState.setTitle(project.getName());
//            canvasState.setCanvasWidth(800);
//            canvasState.setCanvasHeight(600);
//            canvasState.setCanvasColour(Color.WHITE);
//
//            UserSession userSession = new InMemoryUserSession();
//            User user = new User("1351", "Alex", "email", "1234");
//            userSession.setCurrentUser(user);
//
//            // One shared Edit History so Undo/Redo sees every recorded edit
//            EditHistory editHistory = new EditHistory();
//            UndoRedoPresenter undoRedoPresenter = new UndoRedoPresenter(viewModel);
//            UndoRedoInteractor undoRedoInteractor = new UndoRedoInteractor(editHistory, undoRedoPresenter);
//            UndoRedoController undoRedoController = new UndoRedoController(undoRedoInteractor);
//
//            // Free Draw
//            InMemoryProjectDataAccessObject projectDataAccessObject = new InMemoryProjectDataAccessObject();
//            projectDataAccessObject.setCurrentProject(project);
//
//            FreeDrawViewModel freeDrawViewModel = new FreeDrawViewModel();
//            FreeDrawOutputBoundary freeDrawPresenter = new FreeDrawPresenter(freeDrawViewModel, viewModel);
//            FreeDrawInputBoundary freeDrawInteractor =
//                    new FreeDrawInteractor(projectDataAccessObject, freeDrawPresenter, editHistory);
//            FreeDrawController freeDrawController = new FreeDrawController(freeDrawInteractor);
//
//            // Draw Shape
//            DrawShapeViewModel drawShapeViewModel = new DrawShapeViewModel();
//            DrawShapeOutputBoundary drawShapePresenter = new DrawShapePresenter(drawShapeViewModel, viewModel);
//            DrawShapeInputBoundary drawShapeInteractor =
//                    new DrawShapeInteractor(projectDataAccessObject, drawShapePresenter, editHistory);
//            DrawShapeController drawShapeController = new DrawShapeController(drawShapeInteractor);
//
//            // Move Shape (Select tool)
//            MoveShapeOutputBoundary moveShapePresenter = new MoveShapePresenter(drawShapeViewModel, viewModel);
//            MoveShapeInputBoundary moveShapeInteractor =
//                    new MoveShapeInteractor(projectDataAccessObject, moveShapePresenter, editHistory);
//            MoveShapeController moveShapeController = new MoveShapeController(moveShapeInteractor);
//
//            // Move Stroke (Select tool)
//            MoveStrokeOutputBoundary moveStrokePresenter = new MoveStrokePresenter(freeDrawViewModel, viewModel);
//            MoveStrokeInputBoundary moveStrokeInteractor =
//                    new MoveStrokeInteractor(projectDataAccessObject, moveStrokePresenter);
//            MoveStrokeController moveStrokeController = new MoveStrokeController(moveStrokeInteractor);
//
//            // Search for Image (only once; Import Image below also uses searchDAO)
//            SearchForImageDataAccessObject searchDAO = new SearchForImageDataAccessObject();
//            SearchForImageViewModel searchViewModel = new SearchForImageViewModel();
//            SearchForImagePresenter searchPresenter = new SearchForImagePresenter(searchViewModel);
//            SearchForImageInteractor searchInteractor = new SearchForImageInteractor(searchDAO, searchPresenter);
//            SearchForImageController searchController = new SearchForImageController(searchInteractor);
//
//            SavedProjectsDataAccess loadedProjects = new SavedProjectsDataAccess();
//            loadedProjects.saveProject(project);
//            ImportImageOutputBoundary importImagePresenter = new ImportImagePresenter(viewModel);
//            ImageDataAccessObject imageDAO = new ImageDataAccessObject(Paths.get("local_data", "projects"));
//            ImportImageInputBoundary importImageInteractor = new ImportImageInteractor(imageDAO, loadedProjects,
//                    searchDAO, editHistory, importImagePresenter);
//            ImportImageController importImageController = new ImportImageController(importImageInteractor);
//
//            // Generate Colour Palette
//            ColourPaletteViewModel colourPaletteViewModel = new ColourPaletteViewModel();
//            GeneratePaletteOutputBoundary generatePalettePresenter =
//                    new GeneratePalettePresenter(colourPaletteViewModel);
//            GeneratePaletteInputBoundary generatePaletteInteractor =
//                    new GeneratePaletteInteractor(new ColorApiDataAccessObject(), generatePalettePresenter);
//            GeneratePaletteController generatePaletteController =
//                    new GeneratePaletteController(generatePaletteInteractor);
//
//            // Edit Images
//            EditImageOutputBoundary editImagePresenter = new EditImagePresenter(viewModel);
//            EditImageInputBoundary editImageInteractor = new EditImageInteractor(projectDataAccessObject,
//                    editImagePresenter,
//                    editHistory);
//            EditImageController editImageController = new EditImageController(editImageInteractor);
//
//
//            // Save Palette
//            SavePaletteOutputBoundary savePalettePresenter =
//                    new SavePalettePresenter(colourPaletteViewModel);
//            SavePaletteInputBoundary savePaletteInteractor =
//                    new SavePaletteInteractor(projectDataAccessObject, savePalettePresenter);
//            SavePaletteController savePaletteController =
//                    new SavePaletteController(savePaletteInteractor);
//
//            // Publish Project
//            CommunitySaveDataAccess communitySaveDataAccessObject = new CommunitySaveDataAccess();
//            PublishProjectOutputBoundary publishProjectPresenter =
//                    new PublishProjectPresenter(viewModel);
//            PublishProjectInputBoundary publishProjectInteractor =
//                    new PublishProjectInteractor(loadedProjects, communitySaveDataAccessObject,
//                            publishProjectPresenter, userSession);
//            PublishProjectController publishProjectController =
//                    new PublishProjectController(publishProjectInteractor);
//
//            // Manage Layers
//            ManageLayersOutputBoundary manageLayersPresenter =
//                    new ManageLayersPresenter(viewModel);
//            editHistory.addListener(() -> {
//                CanvasState state = viewModel.getState();
//                state.setCanUndo(editHistory.canUndo());
//                state.setCanRedo(editHistory.canRedo());
//
//                String selectedName = state.getSelectedLayerName();
//                boolean selectionExists = project.getCanvas().getLayers()
//                        .stream()
//                        .anyMatch(layer -> layer.getName().equals(selectedName));
//
//                manageLayersPresenter.prepareSuccessView(
//                        new ManageLayersOutputData(
//                                project.getCanvas(),
//                                selectionExists ? selectedName : null
//                        )
//                );
//            });
//            ManageLayersInputBoundary manageLayersInteractor =
//                    new ManageLayersInteractor(loadedProjects, editHistory, manageLayersPresenter);
//            ManageLayersController manageLayersController =
//                    new ManageLayersController(manageLayersInteractor);
//
//            // Export Project
//            ExportProjectOutputBoundary exportProjectPresenter = new ExportProjectPresenter(viewModel);
//            ExportProjectInputBoundary exportProjectInteractor = new ExportProjectInteractor(
//                    new ExportProjectDataAccessObject(), loadedProjects, exportProjectPresenter);
//            ExportProjectController exportProjectController =
//                    new ExportProjectController(exportProjectInteractor);
//
//            // Create the view
//            CanvasView canvasView = new CanvasView(viewModel, freeDrawViewModel, drawShapeViewModel,
//                    colourPaletteViewModel, searchViewModel, viewManagerModel);
//            canvasView.setFreeDrawController(freeDrawController);
//            canvasView.setDrawShapeController(drawShapeController);
//            canvasView.setMoveShapeController(moveShapeController);
//            canvasView.setMoveStrokeController(moveStrokeController);
//            canvasView.setImportImageController(importImageController);
//            canvasView.setSearchForImageController(searchController);
//            canvasView.setUndoRedoController(undoRedoController);
//            canvasView.setGeneratePaletteController(generatePaletteController);
//            canvasView.setSavePaletteController(savePaletteController);
//            canvasView.setManageLayersController(manageLayersController);
//            canvasView.setExportProjectController(exportProjectController);
//            canvasView.setPublishProjectController(publishProjectController);
//            canvasView.setEditImageController(editImageController);
//
//            JFrame frame = new JFrame("Canvas Preview");
//            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//            frame.setSize(1200, 800);
//            frame.setLocationRelativeTo(null);
//            frame.add(canvasView);
//            frame.setVisible(true);
//        });
//    }
//}