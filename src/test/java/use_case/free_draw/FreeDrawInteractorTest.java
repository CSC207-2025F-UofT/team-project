package use_case.free_draw;

import entity.Drawing;
import entity.Layer;
import entity.Project;
import entity.Shape;
import entity.ShapeType;
import org.junit.jupiter.api.Test;
import use_case.undo_redo.EditHistory;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FreeDrawInteractorTest {

    private static class OutputRecorder implements FreeDrawOutputBoundary {
        FreeDrawOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(FreeDrawOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    private static class InMemoryProjectDataAccessObject implements FreeDrawDataAccessInterface {
        Project project;

        InMemoryProjectDataAccessObject(Project project) {
            this.project = project;
        }

        @Override
        public Project getCurrentProject() {
            return project;
        }

        @Override
        public void save(Project project) {
            this.project = project;
        }
    }

    // Helper that turns x, y pairs into a list of points.
    private static List<Point2D.Double> points(double... coords) {
        List<Point2D.Double> result = new ArrayList<>();
        for (int i = 0; i + 1 < coords.length; i += 2) {
            result.add(new Point2D.Double(coords[i], coords[i + 1]));
        }
        return result;
    }

    @Test
    void successNewLayerTest() {
        FreeDrawInputData inputData = new FreeDrawInputData(null, "#ff0000", 3.0, points(10, 20, 30, 40));
        Project project = new Project("Test Project");
        FreeDrawDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        FreeDrawInputBoundary interactor = new FreeDrawInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals("#FF0000", recorder.success.getColour());
        assertEquals(3.0, recorder.success.getWidth());
        assertEquals(points(10, 20, 30, 40), recorder.success.getPoints());
        assertEquals(List.of("Layer 1"), recorder.success.getLayerNames());
        assertNull(recorder.failure);
        List<Layer> layers = project.getCanvas().getLayers();
        assertEquals(1, layers.size());
        assertTrue(layers.get(0) instanceof Drawing);
        assertEquals(recorder.success.getLayerId(), layers.get(0).getLayerId());
        assertEquals(1, ((Drawing) layers.get(0)).getStrokes().size());
    }

    @Test
    void successExistingLayerTest() {
        Project project = new Project("Test Project");
        Drawing drawing = new Drawing("Layer 1");
        project.getCanvas().addLayer(drawing);

        FreeDrawInputData inputData = new FreeDrawInputData(drawing.getLayerId(), "#0000FF", 5.0, points(5, 5));
        FreeDrawDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        FreeDrawInputBoundary interactor = new FreeDrawInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals(drawing.getLayerId(), recorder.success.getLayerId());
        assertNull(recorder.failure);
        assertEquals(1, project.getCanvas().getLayers().size());
        assertEquals(1, drawing.getStrokes().size());
        assertEquals("#0000FF", drawing.getStrokes().get(0).getColour());
    }

    @Test
    void successShapeLayerIdMakesNewLayerTest() {
        Project project = new Project("Test Project");
        Shape shape = new Shape("Layer 1", ShapeType.CIRCLE, "#000000", 2.0, 50.0);
        project.getCanvas().addLayer(shape);

        FreeDrawInputData inputData = new FreeDrawInputData(shape.getLayerId(), "#FF0000", 2.0, points(1, 1));
        FreeDrawDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        FreeDrawInputBoundary interactor = new FreeDrawInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertEquals(List.of("Layer 1", "Layer 2"), recorder.success.getLayerNames());
        assertTrue(project.getCanvas().getLayers().get(1) instanceof Drawing);
    }

    @Test
    void successUndoRedoTest() {
        FreeDrawInputData inputData = new FreeDrawInputData(null, "#FF0000", 2.0, points(0, 0));
        Project project = new Project("Test Project");
        FreeDrawDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();
        EditHistory history = new EditHistory();

        FreeDrawInputBoundary interactor = new FreeDrawInteractor(projectRepository, recorder, history);
        interactor.execute(inputData);
        Layer created = project.getCanvas().getLayers().get(0);

        assertTrue(history.undo());
        assertTrue(project.getCanvas().getLayers().isEmpty());
        assertTrue(history.redo());
        assertSame(created, project.getCanvas().getLayers().get(0));
    }

    @Test
    void failureNoProjectTest() {
        FreeDrawInputData inputData = new FreeDrawInputData(null, "#FF0000", 2.0, points(0, 0));
        FreeDrawDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(null);
        OutputRecorder recorder = new OutputRecorder();
        EditHistory history = new EditHistory();

        FreeDrawInputBoundary interactor = new FreeDrawInteractor(projectRepository, recorder, history);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("No project is open.", recorder.failure);
        assertFalse(history.canUndo());
    }

    @Test
    void failureNoPointsTest() {
        FreeDrawInputData inputData = new FreeDrawInputData(null, "#FF0000", 2.0, new ArrayList<>());
        Project project = new Project("Test Project");
        FreeDrawDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();
        EditHistory history = new EditHistory();

        FreeDrawInputBoundary interactor = new FreeDrawInteractor(projectRepository, recorder, history);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("A stroke needs at least one point.", recorder.failure);
        assertTrue(project.getCanvas().getLayers().isEmpty());
        assertFalse(history.canUndo());
    }

    @Test
    void failureInvalidColourTest() {
        FreeDrawInputData inputData = new FreeDrawInputData(null, "red", 2.0, points(0, 0));
        Project project = new Project("Test Project");
        FreeDrawDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();
        EditHistory history = new EditHistory();

        FreeDrawInputBoundary interactor = new FreeDrawInteractor(projectRepository, recorder, history);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Colour must be a hex string like #FF0000", recorder.failure);
        assertTrue(project.getCanvas().getLayers().isEmpty());
        assertFalse(history.canUndo());
    }

    @Test
    void failureInvalidWidthTest() {
        FreeDrawInputData inputData = new FreeDrawInputData(null, "#FF0000", 0.0, points(0, 0));
        Project project = new Project("Test Project");
        FreeDrawDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();
        EditHistory history = new EditHistory();

        FreeDrawInputBoundary interactor = new FreeDrawInteractor(projectRepository, recorder, history);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Width must be positive", recorder.failure);
        assertTrue(project.getCanvas().getLayers().isEmpty());
        assertFalse(history.canUndo());
    }
}
