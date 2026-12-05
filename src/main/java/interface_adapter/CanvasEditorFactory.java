package interface_adapter;

import data_access.*;
import entity.Project;
import interface_adapter.canvas.*;
import interface_adapter.colour_palette.*;
import interface_adapter.draw_shape.*;
import interface_adapter.free_draw.*;
import interface_adapter.import_image.*;
import interface_adapter.manage_layers.*;
import interface_adapter.move_shape.*;
import interface_adapter.move_stroke.*;
import interface_adapter.search_for_image.*;
import interface_adapter.save_project.*;
import interface_adapter.undo_redo.*;
import use_case.draw_shape.DrawShapeInteractor;
import use_case.free_draw.FreeDrawInteractor;
import use_case.generate_palette.GeneratePaletteInteractor;
import use_case.import_image.ImportImageInteractor;
import use_case.manage_layers.ManageLayersInteractor;
import use_case.move_shape.MoveShapeInteractor;
import use_case.move_stroke.MoveStrokeInteractor;
import use_case.save_palette.SavePaletteInteractor;
import use_case.save_project.SaveProjectInteractor;
import use_case.search_for_image.SearchForImageInteractor;
import use_case.undo_redo.*;
import view.CanvasView;
import java.awt.Color;
import java.nio.file.Paths;

/** Shared wiring for the standalone canvas and AppBuilder. One instance per project. */
public final class CanvasEditorFactory {
    private CanvasEditorFactory() { }

    public static CanvasView create(Project project, SavedProjectsDataAccess projects,
                                    CanvasViewModel canvasModel) {
        projects.setCurrentProject(project);
        CanvasState state = canvasModel.getState();
        state.setProjectId(project.getId());
        state.setTitle(project.getName());
        state.setCanvasWidth(project.getCanvas().getWidth());
        state.setCanvasHeight(project.getCanvas().getHeight());
        state.setCanvasColour(Color.decode(project.getCanvas().getBackgroundColor()));
        state.setCanvas(project.getCanvas());
        FreeDrawViewModel free = new FreeDrawViewModel();
        DrawShapeViewModel shapes = new DrawShapeViewModel();
        ColourPaletteViewModel palette = new ColourPaletteViewModel();
        SearchForImageViewModel search = new SearchForImageViewModel();
        EditHistory history = new EditHistory();
        SaveProjectDataAccess save = new SaveProjectDataAccess(projects);
        ProjectHistorySynchronizer sync = new ProjectHistorySynchronizer(
                () -> project, history, canvasModel, free, shapes);
        history.addListener(() -> {
            save.markDirty(project.getId());
            sync.run();
        });
        CanvasView view = new CanvasView(canvasModel, free, shapes, palette, search);
        view.setUndoRedoController(new UndoRedoController(new UndoRedoInteractor(
                history, new UndoRedoPresenter(canvasModel))));
        view.setFreeDrawController(new FreeDrawController(new FreeDrawInteractor(
                projects, new FreeDrawPresenter(free), history)));
        view.setDrawShapeController(new DrawShapeController(new DrawShapeInteractor(
                projects, new DrawShapePresenter(shapes), history)));
        view.setMoveShapeController(new MoveShapeController(new MoveShapeInteractor(
                projects, new MoveShapePresenter(shapes), history)));
        view.setMoveStrokeController(new MoveStrokeController(new MoveStrokeInteractor(
                projects, new MoveStrokePresenter(free), history)));
        SearchForImageDataAccessObject searchDao = new SearchForImageDataAccessObject();
        view.setSearchForImageController(new SearchForImageController(new SearchForImageInteractor(
                searchDao, new SearchForImagePresenter(search))));
        view.setImportImageController(new ImportImageController(new ImportImageInteractor(
                new ImageDataAccessObject(Paths.get("local_data", "projects")), projects,
                searchDao, history, new ImportImagePresenter(canvasModel))));
        view.setManageLayersController(new ManageLayersController(new ManageLayersInteractor(
                projects, history, new ManageLayersPresenter(canvasModel))));
        view.setSaveProjectController(new SaveProjectController(new SaveProjectInteractor(
                save, new SaveProjectPresenter(canvasModel))));
        view.setGeneratePaletteController(new GeneratePaletteController(new GeneratePaletteInteractor(
                new ColorApiDataAccessObject(), new GeneratePalettePresenter(palette))));
        view.setSavePaletteController(new SavePaletteController(new SavePaletteInteractor(
                projects, new SavePalettePresenter(palette) {
                    @Override
                    public void prepareSuccessView(use_case.save_palette.SavePaletteOutputData output) {
                        save.markDirty(project.getId());
                        super.prepareSuccessView(output);
                    }
                })));
        sync.run();
        return view;
    }
}
