package use_case.draw_shape;

import entity.Layer;
import entity.Project;
import entity.Shape;
import entity.ShapeType;
import org.junit.jupiter.api.Test;
import use_case.undo_redo.EditHistory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DrawShapeInteractorTest {

    private static class OutputRecorder implements DrawShapeOutputBoundary {
        DrawShapeOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(DrawShapeOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    private static class InMemoryProjectDataAccessObject implements DrawShapeDataAccessInterface {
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

    @Test
    void successTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("circle", "#ff69b4", "2", 100, 200, 40);
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals("CIRCLE", recorder.success.getShapeType());
        assertEquals("#FF69B4", recorder.success.getColour());
        assertEquals(2.0, recorder.success.getWidth());
        assertEquals(40.0, recorder.success.getSize());
        assertTrue(recorder.success.isVisible());
        assertEquals(List.of("Layer 1"), recorder.success.getLayerNames());
        assertNull(recorder.failure);
        List<Layer> layers = project.getCanvas().getLayers();
        assertEquals(1, layers.size());
        assertTrue(layers.get(0) instanceof Shape);
        assertEquals(ShapeType.CIRCLE, ((Shape) layers.get(0)).getType());
    }

    @Test
    void successShapeIsCentredTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("square", "#000000", "1", 100, 200, 40);
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals(80.0, recorder.success.getX());
        assertEquals(180.0, recorder.success.getY());
        assertNull(recorder.failure);
    }

    @Test
    void successAllShapeTypesTest() {
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);

        for (String type : new String[] {"circle", "square", "star", "heart"}) {
            DrawShapeInputData inputData = new DrawShapeInputData(type, "#123456", "1", 50, 50, 20);
            OutputRecorder recorder = new OutputRecorder();

            DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
            interactor.execute(inputData);

            assertNotNull(recorder.success);
            assertEquals(type.trim().toUpperCase(), recorder.success.getShapeType());
            assertNull(recorder.failure);
        }
        assertEquals(4, project.getCanvas().getLayers().size());
    }

    @Test
    void successUndoRedoTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("star", "#FFD700", "2", 50, 50, 30);
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();
        EditHistory history = new EditHistory();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, history);
        interactor.execute(inputData);
        Layer shape = project.getCanvas().getLayers().get(0);

        assertTrue(history.undo());
        assertTrue(project.getCanvas().getLayers().isEmpty());
        assertTrue(history.redo());
        assertSame(shape, project.getCanvas().getLayers().get(0));
    }

    @Test
    void failureNoProjectTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("circle", "#000000", "1", 0, 0, 10);
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(null);
        OutputRecorder recorder = new OutputRecorder();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("No project is open.", recorder.failure);
    }

    @Test
    void failureInvalidShapeTypeTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("triangle", "#000000", "1", 0, 0, 10);
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Please choose a circle, square, star or heart.", recorder.failure);
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }

    @Test
    void failureInvalidWidthTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("circle", "#000000", "abc", 0, 0, 10);
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Width must be a positive number.", recorder.failure);
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }

    @Test
    void failureNegativeWidthTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("circle", "#000000", "-2", 0, 0, 10);
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Width must be a positive number.", recorder.failure);
    }

    @Test
    void failureInvalidSizeTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("circle", "#000000", "1", 0, 0, 0);
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Shape size must be positive.", recorder.failure);
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }

    @Test
    void failureInvalidColourTest() {
        DrawShapeInputData inputData = new DrawShapeInputData("circle", "pink", "1", 0, 0, 10);
        Project project = new Project("Shape Project");
        DrawShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        DrawShapeInputBoundary interactor = new DrawShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Colour must be a hex string like #FF0000", recorder.failure);
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }
}
