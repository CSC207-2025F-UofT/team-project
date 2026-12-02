package use_case.manage_layers;

import entity.Canvas;
import entity.Layer;
import entity.Project;
import use_case.undo_redo.EditHistory;

import java.util.List;

public class ManageLayersInteractorTest {

    public static void main(String[] args) {
        reorderMovesLayerAndCanBeUndone();
        toggleVisibilityFlipsLayer();
        deleteRemovesLayerAndCanBeUndone();
        invalidIndexesFail();
        System.out.println("All manual checks passed.");
    }

    private static void reorderMovesLayerAndCanBeUndone() {
        Fixture f = new Fixture();
        f.interactor.reorderLayer(new ReorderLayersInputData("p1", 0, 2));
        check(f.canvas.getLayers().equals(List.of(f.b, f.c, f.a)), "Reorder moves the layer");
        check(f.presenter.success, "Reorder reports success");

        f.history.undo();
        check(f.canvas.getLayers().equals(List.of(f.a, f.b, f.c)), "Undo restores the order");
    }

    private static void toggleVisibilityFlipsLayer() {
        Fixture f = new Fixture();
        check(f.b.isVisible(), "Layer starts visible");
        f.interactor.toggleVisibility(new LayerInputData("p1", 1));
        check(!f.b.isVisible(), "Toggle hides the layer");
        check(f.presenter.success, "Toggle reports success");
    }

    private static void deleteRemovesLayerAndCanBeUndone() {
        Fixture f = new Fixture();
        f.interactor.deleteLayer(new LayerInputData("p1", 1));
        check(f.canvas.getLayers().equals(List.of(f.a, f.c)), "Delete removes the layer");
        check(f.presenter.success, "Delete reports success");

        f.history.undo();
        check(f.canvas.getLayers().equals(List.of(f.a, f.b, f.c)), "Undo restores the layer");
    }

    private static void invalidIndexesFail() {
        Fixture f = new Fixture();

        f.interactor.reorderLayer(new ReorderLayersInputData("p1", 0, 5));
        check("Invalid layer position.".equals(f.presenter.error), "Invalid reorder target fails");

        f.interactor.toggleVisibility(new LayerInputData("p1", -1));
        check("No layer selected.".equals(f.presenter.error), "Toggle with no selection fails");

        f.interactor.deleteLayer(new LayerInputData("p1", 7));
        check("No layer selected.".equals(f.presenter.error), "Delete with a bad index fails");
        check(f.canvas.getLayers().size() == 3, "Failed actions leave layers unchanged");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("FAILED: " + description);
        }
        System.out.println("PASS: " + description);
    }

    private static class TestLayer extends Layer {
        TestLayer(String name) {
            super(name);
        }
    }

    private static class TestPresenter implements ManageLayersOutputBoundary {
        private boolean success;
        private String error;

        @Override
        public void prepareSuccessView(ManageLayersOutputData outputData) {
            success = true;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            success = false;
            error = errorMessage;
        }
    }

    private static class Fixture {
        private final Project project = new Project("Test project");
        private final Canvas canvas = project.getCanvas();
        private final Layer a = new TestLayer("A");
        private final Layer b = new TestLayer("B");
        private final Layer c = new TestLayer("C");
        private final EditHistory history = new EditHistory();
        private final TestPresenter presenter = new TestPresenter();
        private final ManageLayersInteractor interactor;

        Fixture() {
            canvas.addLayer(a);
            canvas.addLayer(b);
            canvas.addLayer(c);
            interactor = new ManageLayersInteractor(projectId -> project, history, presenter);
        }
    }
}