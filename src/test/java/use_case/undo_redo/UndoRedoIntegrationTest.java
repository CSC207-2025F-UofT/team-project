package use_case.undo_redo;

import data_access.SavedProjectsDataAccess;
import data_access.SaveProjectDataAccess;
import entity.*;
import interface_adapter.canvas.*;
import interface_adapter.free_draw.*;
import interface_adapter.draw_shape.*;
import interface_adapter.move_shape.*;
import interface_adapter.move_stroke.*;
import interface_adapter.import_image.ImportImagePresenter;
import interface_adapter.undo_redo.*;
import use_case.free_draw.*;
import use_case.draw_shape.*;
import use_case.move_shape.*;
import use_case.move_stroke.*;
import use_case.import_image.ImportImageOutputData;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;

/** Run main explicitly: this repository uses standalone tests, not JUnit. */
public class UndoRedoIntegrationTest {
    private static int checks;
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        Project project = new Project("Undo integration");
        SavedProjectsDataAccess dao = new SavedProjectsDataAccess();
        dao.setCurrentProject(project);
        EditHistory history = new EditHistory();
        CanvasViewModel canvas = new CanvasViewModel();
        FreeDrawViewModel free = new FreeDrawViewModel();
        DrawShapeViewModel shapes = new DrawShapeViewModel();
        ProjectHistorySynchronizer sync = new ProjectHistorySynchronizer(
                () -> project, history, canvas, free, shapes);
        SaveProjectDataAccess save = new SaveProjectDataAccess(dao);
        history.addListener(() -> { save.markDirty(project.getId()); sync.run(); });
        UndoRedoInteractor undo = new UndoRedoInteractor(history, new UndoRedoPresenter(canvas));
        FreeDrawInteractor draw = new FreeDrawInteractor(dao, new FreeDrawPresenter(free), history);
        draw.execute(new FreeDrawInputData(null, "#000000", 3,
                Arrays.asList(new Point2D.Double(0.1, 0.2), new Point2D.Double(2.5, 4.5))));
        check(project.getCanvas().getLayers().size() == 1, "First stroke creates one layer");
        check(free.getState().getDrawnStrokes().size() == 1, "No duplicate displayed stroke");
        Drawing drawing = (Drawing) project.getCanvas().getLayers().get(0);
        Stroke stroke = drawing.getStrokes().get(0);
        String strokeId = stroke.getStrokeId();
        undo.undo();
        check(project.getCanvas().isEmpty(), "First stroke and layer undo atomically");
        check(free.getState().getDrawnStrokes().isEmpty(), "Undo clears displayed strokes");
        check(free.getState().getActiveLayerId() == null, "Removed active layer reset");
        check(canvas.getState().getCanRedo(), "Redo available");
        undo.redo();
        check(free.getState().getDrawnStrokes().size() == 1, "Redo restores stroke display");
        check(free.getState().getDrawnStrokes().get(0).getStrokeId().equals(strokeId), "ID preserved");
        draw.execute(new FreeDrawInputData(drawing.getLayerId(), "#FF0000", 2,
                Arrays.asList(new Point2D.Double(4, 5))));
        check(drawing.getStrokes().size() == 2, "Second stroke on same layer");
        undo.undo();
        check(drawing.getStrokes().size() == 1 && project.getCanvas().getLayers().size() == 1,
                "Undo second stroke retains layer");
        check(free.getState().getDrawnStrokes().size() == 1, "Display second stroke removed");
        // Moving after undo invalidates redo and keeps exact coordinates over repeated cycles.
        MoveStrokeInteractor move = new MoveStrokeInteractor(dao, new MoveStrokePresenter(free), history);
        move.execute(new MoveStrokeInputData(drawing.getLayerId(), strokeId, 0.3, 0.7));
        check(!history.canRedo(), "New action clears redo");
        double movedX = stroke.getPoints().get(0).x;
        for (int i = 0; i < 50; i++) {
            undo.undo();
            check(stroke.getPoints().get(0).x == 0.1, "Exact original position restored");
            undo.redo();
            check(stroke.getPoints().get(0).x == movedX, "Exact moved position restored");
        }
        check(free.getState().getDrawnStrokes().get(0).getPoints().get(0).x == movedX,
                "Moved stroke display synchronized");
        DrawShapeInteractor shapeDraw = new DrawShapeInteractor(dao, new DrawShapePresenter(shapes), history);
        shapeDraw.execute(new DrawShapeInputData("CIRCLE", "#123456", "3", 100, 100, 80));
        check(shapes.getState().getDrawnShapes().size() == 1, "Shape shown once");
        Shape shape = (Shape) project.getCanvas().getLayers().get(1);
        int originalX = shape.getX();
        MoveShapeInteractor moveShape = new MoveShapeInteractor(dao, new MoveShapePresenter(shapes), history);
        moveShape.execute(new MoveShapeInputData(shape.getLayerId(), 125, 140));
        check(shapes.getState().getDrawnShapes().get(0).getX() == 125, "Shape move displayed");
        undo.undo();
        check(shape.getX() == originalX, "Shape position undo");
        check(shapes.getState().getDrawnShapes().get(0).getX() == originalX, "Shape display undo");
        undo.redo();
        check(shape.getX() == 125, "Shape position redo");
        history.execute(new ToggleVisibilityCommand(shape));
        check(shapes.getState().getDrawnShapes().isEmpty(), "Hidden shape removed from display");
        undo.undo();
        check(shapes.getState().getDrawnShapes().size() == 1, "Visibility restored");
        history.execute(new DeleteLayerCommand(project.getCanvas(), shape));
        check(shapes.getState().getDrawnShapes().isEmpty(), "Deleted shape removed from display");
        undo.undo();
        check(project.getCanvas().getLayers().get(1) == shape, "Delete undo restores same layer at index");
        history.execute(new ReorderLayerCommand(project.getCanvas(), shape, 0));
        check(canvas.getState().getLayerNames().get(0).equals(shape.getName()), "Layer order sync");
        undo.undo();
        check(project.getCanvas().getLayers().get(1) == shape, "Layer reorder undo");
        Image image = new Image("Photo", "unused.png", new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB));
        history.execute(new CreateLayerCommand(project.getCanvas(), image));
        new ImportImagePresenter(canvas).prepareSuccessView(new ImportImageOutputData(project.getCanvas()));
        check(canvas.getState().getImages().size() == 1, "Image import shown once");
        save.markSaved(project.getId());
        check(!save.needsSaving(project.getId()), "Save marks clean");
        undo.undo();
        check(canvas.getState().getImages().isEmpty(), "Image undo updates display");
        check(save.needsSaving(project.getId()), "Undo marks project dirty");
        undo.redo();
        check(canvas.getState().getImages().size() == 1, "Image redo updates display");
        int layers = project.getCanvas().getLayers().size();
        history.clear();
        check(!canvas.getState().getCanUndo() && !canvas.getState().getCanRedo(), "Clear resets buttons");
        check(project.getCanvas().getLayers().size() == layers, "Clear preserves project");
        undo.undo();
        check(canvas.getState().getErrorMessage().contains("no actions"), "Empty undo reports failure");
        System.out.println("PASS: " + checks + " integration checks");
    }
}
