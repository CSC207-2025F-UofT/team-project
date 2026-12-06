package use_case.move_shape;

import entity.Drawing;
import entity.Project;
import entity.Shape;
import entity.ShapeType;
import org.junit.jupiter.api.Test;
import use_case.undo_redo.EditHistory;

import static org.junit.jupiter.api.Assertions.*;

class MoveShapeInteractorTest {

    private static class OutputRecorder implements MoveShapeOutputBoundary {
        MoveShapeOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(MoveShapeOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    private static class InMemoryProjectDataAccessObject implements MoveShapeDataAccessInterface {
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

    private static Project projectWithShape(Shape shape) {
        Project project = new Project("Move Project");
        shape.setPosition(10, 10);
        project.getCanvas().addLayer(shape);
        return project;
    }

    @Test
    void successTest() {
        Shape shape = new Shape("Layer 1", ShapeType.SQUARE, "#000000", 1.0, 20.0);
        Project project = projectWithShape(shape);
        MoveShapeInputData inputData = new MoveShapeInputData(shape.getLayerId(), 150, 75);
        MoveShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        MoveShapeInputBoundary interactor = new MoveShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals(shape.getLayerId(), recorder.success.getLayerId());
        assertEquals(150.0, recorder.success.getX());
        assertEquals(75.0, recorder.success.getY());
        assertNull(recorder.failure);
        assertEquals(150, shape.getX());
        assertEquals(75, shape.getY());
    }

    @Test
    void successUndoRedoTest() {
        Shape shape = new Shape("Layer 1", ShapeType.SQUARE, "#000000", 1.0, 20.0);
        Project project = projectWithShape(shape);
        MoveShapeInputData inputData = new MoveShapeInputData(shape.getLayerId(), 200, 300);
        MoveShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();
        EditHistory history = new EditHistory();

        MoveShapeInputBoundary interactor = new MoveShapeInteractor(projectRepository, recorder, history);
        interactor.execute(inputData);

        assertTrue(history.undo());
        assertEquals(10, shape.getX());
        assertEquals(10, shape.getY());
        assertTrue(history.redo());
        assertEquals(200, shape.getX());
        assertEquals(300, shape.getY());
    }

    @Test
    void failureShapeDoesNotExistTest() {
        Shape shape = new Shape("Layer 1", ShapeType.SQUARE, "#000000", 1.0, 20.0);
        Project project = projectWithShape(shape);
        MoveShapeInputData inputData = new MoveShapeInputData("missing-id", 50, 50);
        MoveShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        MoveShapeInputBoundary interactor = new MoveShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("That shape no longer exists.", recorder.failure);
        assertEquals(10, shape.getX());
    }

    @Test
    void failureLayerIsNotAShapeTest() {
        Project project = new Project("Move Project");
        Drawing drawing = new Drawing("Layer 1");
        project.getCanvas().addLayer(drawing);
        MoveShapeInputData inputData = new MoveShapeInputData(drawing.getLayerId(), 50, 50);
        MoveShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        MoveShapeInputBoundary interactor = new MoveShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("That shape no longer exists.", recorder.failure);
        assertEquals(0, drawing.getX());
    }

    @Test
    void failureNoProjectTest() {
        MoveShapeInputData inputData = new MoveShapeInputData("any-id", 50, 50);
        MoveShapeDataAccessInterface projectRepository = new InMemoryProjectDataAccessObject(null);
        OutputRecorder recorder = new OutputRecorder();

        MoveShapeInputBoundary interactor = new MoveShapeInteractor(projectRepository, recorder, new EditHistory());
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("That shape no longer exists.", recorder.failure);
    }
}
