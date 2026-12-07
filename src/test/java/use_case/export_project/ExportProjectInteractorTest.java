package use_case.export_project;

import entity.Canvas;
import entity.Drawing;
import entity.Image;
import entity.Project;
import entity.Stroke;
import use_case.LoadedProjectDataAccessInterface;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ExportProjectInteractorTest {

    public static void main(String[] args) {
        successfulExportHasCanvasSizeAndBackground();
        higherIndexLayerIsDrawnOnTop();
        hiddenLayerIsNotExported();
        drawingStrokesAreExported();
        saveFailureReportsError();
        missingProjectReportsError();
        System.out.println("All manual checks passed.");
    }

    private static void successfulExportHasCanvasSizeAndBackground() {
        Fixture f = new Fixture();
        f.run("p1");
        check(f.presenter.success, "Export reports success");
        check("out.png".equals(f.presenter.path), "Success reports the file path");
        check(f.dao.lastImage.getWidth() == 800 && f.dao.lastImage.getHeight() == 600,
                "Image has the canvas size");
        check(rgb(f.dao.lastImage, 0, 0) == 0xFFFFFF, "Background colour is rendered");
    }

    private static void higherIndexLayerIsDrawnOnTop() {
        Fixture f = new Fixture();
        f.canvas.addLayer(solidImage("A", Color.RED));
        f.canvas.addLayer(solidImage("B", Color.BLUE));
        f.run("p1");
        check(rgb(f.dao.lastImage, 50, 50) == 0x0000FF, "Last layer in the list is on top");
    }

    private static void hiddenLayerIsNotExported() {
        Fixture f = new Fixture();
        Image a = solidImage("A", Color.RED);
        Image b = solidImage("B", Color.BLUE);
        f.canvas.addLayer(a);
        f.canvas.addLayer(b);
        b.toggleLayer();
        f.run("p1");
        check(rgb(f.dao.lastImage, 50, 50) == 0xFF0000, "Hidden layer is not exported");
    }

    private static void drawingStrokesAreExported() {
        Fixture f = new Fixture();
        Drawing drawing = new Drawing("Drawing");
        Stroke stroke = new Stroke("#FF0000", 10);
        stroke.addPoint(10, 10);
        stroke.addPoint(100, 10);
        drawing.addStroke(stroke);
        f.canvas.addLayer(drawing);
        f.run("p1");
        check(rgb(f.dao.lastImage, 50, 10) == 0xFF0000, "Stroke pixels are exported");
        check(rgb(f.dao.lastImage, 50, 100) == 0xFFFFFF, "Area away from the stroke stays background");
    }

    private static void saveFailureReportsError() {
        Fixture f = new Fixture();
        f.dao.fail = true;
        f.run("p1");
        check(!f.presenter.success, "Failed save does not report success");
        check("Failed to save the PNG file.".equals(f.presenter.error), "Failed save reports an error");
    }

    private static void missingProjectReportsError() {
        Fixture f = new Fixture();
        f.run("no-such-project");
        check("No open project to export.".equals(f.presenter.error), "Missing project reports an error");
        check(f.dao.lastImage == null, "Nothing is saved for a missing project");
    }

    private static int rgb(BufferedImage image, int x, int y) {
        return image.getRGB(x, y) & 0xFFFFFF;
    }

    private static Image solidImage(String name, Color colour) {
        BufferedImage img = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(colour);
        g.fillRect(0, 0, 100, 100);
        g.dispose();
        return new Image(name, "test/" + name + ".png", img);
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("FAILED: " + description);
        }
        System.out.println("PASS: " + description);
    }

    private static class FakeExportDataAccess implements ExportProjectDataAccessInterface {
        private BufferedImage lastImage;
        private boolean fail;

        @Override
        public void savePng(BufferedImage image, File destination) throws IOException {
            if (fail) {
                throw new IOException("disk error");
            }
            lastImage = image;
        }
    }

    private static class FakeLoadedProjects implements LoadedProjectDataAccessInterface {
        private final Project project;

        FakeLoadedProjects(Project project) {
            this.project = project;
        }

        @Override
        public Project getProject(String projectId) {
            return project.getId().equals(projectId) ? project : null;
        }

        @Override
        public void setCurrentProject(Project project) {

        }

        @Override
        public Project getCurrentProject() {
            return null;
        }

        @Override
        public boolean containsProject(String projectId) {
            return project.getId().equals(projectId);
        }

        @Override
        public void saveProject(Project project) { }

        @Override
        public void unloadProject(String projectId) { }
    }

    private static class TestPresenter implements ExportProjectOutputBoundary {
        private boolean success;
        private String error;
        private String path;

        @Override
        public void prepareSuccessView(ExportProjectOutputData outputData) {
            success = true;
            path = outputData.getExportedPath();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            success = false;
            error = errorMessage;
        }
    }

    private static class Fixture {
        private final Project project = new Project("Test project", "p1");
        private final Canvas canvas = project.getCanvas();
        private final FakeExportDataAccess dao = new FakeExportDataAccess();
        private final TestPresenter presenter = new TestPresenter();
        private final ExportProjectInteractor interactor =
                new ExportProjectInteractor(dao, new FakeLoadedProjects(project), presenter);

        void run(String projectId) {
            interactor.execute(new ExportProjectInputData(projectId, new File("out.png")));
        }
    }
}