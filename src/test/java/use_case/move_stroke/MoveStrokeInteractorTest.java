package use_case.move_stroke;

import entity.Drawing;
import entity.Project;
import entity.Shape;
import entity.ShapeType;
import entity.Stroke;
import org.junit.jupiter.api.Test;

import java.awt.geom.Point2D;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MoveStrokeInteractorTest {

    private static class OutputRecorder implements MoveStrokeOutputBoundary {
        MoveStrokeOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(MoveStrokeOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    private static class InMemoryProjectDataAccessObject implements MoveStrokeDataAccessInterface {
        Project project;
        int saveCount;

        InMemoryProjectDataAccessObject(Project project) {
            this.project = project;
        }

        @Override
        public Project getCurrentProject() {
            return project;
        }

        @Override
        public void save(Project project) {
            saveCount++;
        }
    }

    private static Stroke makeStroke() {
        Stroke stroke = new Stroke("#FF0000", 2.0);
        stroke.addPoint(0, 0);
        stroke.addPoint(10, 20);
        return stroke;
    }

    @Test
    void successTest() {
        Project project = new Project("Stroke Project");
        Drawing drawing = new Drawing("Layer 1");
        Stroke stroke = makeStroke();
        drawing.addStroke(stroke);
        project.getCanvas().addLayer(drawing);

        MoveStrokeInputData inputData = new MoveStrokeInputData(drawing.getLayerId(), stroke.getStrokeId(), 5, -3);
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        MoveStrokeInputBoundary interactor = new MoveStrokeInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        List<Point2D.Double> expected = List.of(new Point2D.Double(5, -3), new Point2D.Double(15, 17));
        assertNotNull(recorder.success);
        assertEquals(stroke.getStrokeId(), recorder.success.getStrokeId());
        assertEquals(expected, recorder.success.getPoints());
        assertNull(recorder.failure);
        assertEquals(expected, stroke.getPoints());
        assertEquals(1, projectRepository.saveCount);
    }

    @Test
    void successOnlyChosenStrokeMovesTest() {
        Project project = new Project("Stroke Project");
        Drawing drawing = new Drawing("Layer 1");
        Stroke stroke = makeStroke();
        Stroke other = new Stroke("#00FF00", 1.0);
        other.addPoint(100, 100);
        drawing.addStroke(stroke);
        drawing.addStroke(other);
        project.getCanvas().addLayer(drawing);

        MoveStrokeInputData inputData = new MoveStrokeInputData(drawing.getLayerId(), stroke.getStrokeId(), 10, 10);
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        MoveStrokeInputBoundary interactor = new MoveStrokeInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertEquals(List.of(new Point2D.Double(100, 100)), other.getPoints());
    }

    @Test
    void failureStrokeDoesNotExistTest() {
        Project project = new Project("Stroke Project");
        Drawing drawing = new Drawing("Layer 1");
        Stroke stroke = makeStroke();
        drawing.addStroke(stroke);
        project.getCanvas().addLayer(drawing);

        MoveStrokeInputData inputData = new MoveStrokeInputData(drawing.getLayerId(), "missing-stroke", 5, 5);
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        MoveStrokeInputBoundary interactor = new MoveStrokeInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("That stroke no longer exists.", recorder.failure);
        assertEquals(new Point2D.Double(0, 0), stroke.getPoints().get(0));
        assertEquals(0, projectRepository.saveCount);
    }

    @Test
    void failureWrongLayerTest() {
        Project project = new Project("Stroke Project");
        Drawing drawing = new Drawing("Layer 1");
        Stroke stroke = makeStroke();
        drawing.addStroke(stroke);
        Shape shape = new Shape("Layer 2", ShapeType.HEART, "#000000", 1.0, 10.0);
        project.getCanvas().addLayer(drawing);
        project.getCanvas().addLayer(shape);

        MoveStrokeInputData inputData = new MoveStrokeInputData(shape.getLayerId(), stroke.getStrokeId(), 5, 5);
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        MoveStrokeInputBoundary interactor = new MoveStrokeInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("That stroke no longer exists.", recorder.failure);
    }

    @Test
    void failureNoProjectTest() {
        MoveStrokeInputData inputData = new MoveStrokeInputData("any-layer", "any-stroke", 5, 5);
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(null);
        OutputRecorder recorder = new OutputRecorder();

        MoveStrokeInputBoundary interactor = new MoveStrokeInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("That stroke no longer exists.", recorder.failure);
        assertEquals(0, projectRepository.saveCount);
    }
}
