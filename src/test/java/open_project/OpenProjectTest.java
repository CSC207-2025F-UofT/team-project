package open_project;

import interface_adapter.canvas.CanvasState;

import data_access.*;
import entity.*;
import interface_adapter.home.HomeViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.open_project.OpenProjectPresenter;
import use_case.authentication.UserSession;
import use_case.open_project.*;
import use_case.save_project.*;
import use_case.create_project.*;
import use_case.undo_redo.EditHistory;
import view.ViewManager;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;

/** Tests Save/Open and the real Swing views using isolated temporary files. */
public class OpenProjectTest {
    @org.junit.jupiter.api.io.TempDir
    Path directory;
    private static void check(boolean value, String message) {
        org.junit.jupiter.api.Assertions.assertTrue(value, message);
    }
    private static class Saves implements SaveProjectOutputBoundary {
        int success;
        int errors;
        boolean saved;
        public void prepareSuccessView(SaveProjectOutputData data) { success++; saved = data.isSaved(); }
        public void prepareFailView(String error) { errors++; }
    }
    private static class Opens implements OpenProjectOutputBoundary {
        final OpenProjectPresenter presenter;
        int errors;
        int success;
        Opens(OpenProjectPresenter presenter) { this.presenter = presenter; }
        public void prepareProjectListView(List<SavedProjectSummary> data) { presenter.prepareProjectListView(data); }
        public void prepareSuccessView(OpenProjectOutputData data) { success++; presenter.prepareSuccessView(data); }
        public void prepareFailView(String error) { errors++; }
    }
    @org.junit.jupiter.api.Test
    void saveOpenWorkflowPreservesStateAndRejectsInvalidRequests() throws Exception {
        Path index = directory.resolve("local_data/projects.csv");
        Path userFile = new File("local_data/auth-preview/users.csv").toPath();
        UserSession session = new FileUserDataAccessObject(userFile);
        User user = new User("test", "Test User", "test@example.com", "hash");
        session.setCurrentUser(user);
        SavedProjectsDataAccess initial = new SavedProjectsDataAccess(index);
        Project project = new Project("Round trip");
        project.getCanvas().resize(24, 20);
        project.getCanvas().changeBackgroundColor("#F0F0F0");
        project.getPalette().setName("Test palette");
        project.getPalette().generate("#FF0000", "test", Arrays.asList("#FF0000", "#0000FF"));
        Drawing drawing = new Drawing("1", "Ink", 2, 3);
        drawing.adjustTransparency(0.5);
        Stroke stroke = new Stroke("#FF0000", 3);
        stroke.addPoint(1, 1); stroke.addPoint(8, 8);
        drawing.addStroke(stroke);
        project.getCanvas().addLayer(drawing);
        BufferedImage pixels = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        pixels.setRGB(0, 0, 0xFF0000FF);
        Image image = new Image("2", "Photo", 3, 4, "unused-original.png", pixels);
        project.getCanvas().addLayer(image);
        Drawing hidden = new Drawing("3", "Hidden", 0, 0);
        hidden.toggleLayer();
        project.getCanvas().addLayer(hidden);
        initial.setCurrentProject(project);
        Saves saves = new Saves();
        SaveProjectInteractor save = new SaveProjectInteractor(initial, saves);
        save.execute(new SaveProjectInputData(project.getId()));
        check(saves.success == 1 && saves.saved, "First save writes data");
        check(!initial.needsSaving(project.getId()), "Successful save clears dirty state");
        byte[] indexBefore = Files.readAllBytes(index);
        save.execute(new SaveProjectInputData(project.getId()));
        check(saves.success == 2 && !saves.saved, "Unmodified second save is skipped");
        check(Arrays.equals(indexBefore, Files.readAllBytes(index)), "Skipped save leaves index unchanged");
        SavedProjectsDataAccess reopened = new SavedProjectsDataAccess(index);
        HomeViewModel home = new HomeViewModel();
        CanvasViewModel canvas = new CanvasViewModel();
        FreeDrawViewModel free = new FreeDrawViewModel();
        ViewManagerModel views = new ViewManagerModel();
        Opens opens = new Opens(new OpenProjectPresenter(home, canvas, free, views));
        OpenProjectInteractor open = new OpenProjectInteractor(reopened, opens, session);
        open.refreshProjects();
        check(home.getState().getSavedProjects().size() == 1, "Catalog lists saved project");
        check(home.getState().getSavedProjects().get(0).getId().equals(project.getId()), "Catalog carries original ID");
        open.execute(new OpenProjectInputData(project.getId()));
        Project restored = reopened.getCurrentProject();
        check(restored != project, "Open after restart reads a fresh entity");
        check(restored.getId().equals(project.getId()), "Project ID round trip");
        check(restored.getName().equals("Round trip"), "Name round trip");
        check(restored.getCanvas().getWidth() == 24 && restored.getCanvas().getHeight() == 20, "Dimensions round trip");
        check(restored.getCanvas().getBackgroundColor().equals("#F0F0F0"), "Background round trip");
        check(restored.getPalette().getColours().equals(project.getPalette().getColours()), "Palette colours round trip");
        check(restored.getPalette().getBaseColour().equals("#FF0000"), "Palette base round trip");
        check(restored.getCanvas().getLayers().size() == 3, "All layers restored");
        Drawing restoredDrawing = (Drawing) restored.getCanvas().getLayers().get(0);
        Image restoredImage = (Image) restored.getCanvas().getLayers().get(1);
        check(restoredDrawing.getLayerId().equals(drawing.getLayerId()), "Drawing ID preserved");
        check(restoredImage.getLayerId().equals(image.getLayerId()), "Image ID preserved");
        check(restoredDrawing.getX() == 2 && restoredDrawing.getY() == 3, "Layer coordinates preserved");
        check(restoredDrawing.getTransparency() == 0.5, "Layer transparency preserved");
        check(!restored.getCanvas().getLayers().get(2).isVisible(), "Hidden state preserved");
        check(restoredDrawing.getStrokes().get(0).getPoints().get(1).x == 8, "Stroke points restored");
        check(restoredDrawing.getStrokes().get(0).getWidth() == 3, "Stroke width restored");
        check(restoredImage.getEditedImage().getRGB(0, 0) == 0xFF0000FF, "Edited image pixels restored");
        check(!reopened.needsSaving(restored.getId()), "Freshly loaded saved project is clean");
        check(views.getCurrentViewName().equals(CanvasViewModel.VIEW_NAME), "Presenter switches to Canvas");
        check(canvas.getState().getProjectId().equals(restored.getId()), "Canvas has current ID");
        check(canvas.getState().getLayers().stream().filter(interface_adapter.canvas.DrawnLayer::isVisible).count() == 2, "Visible drawing and image both displayed");
        check(((CanvasState.DrawnDrawing) canvas.getState().getLayers().get(0)).getStrokes().get(0).getPoints().get(0).x == restoredDrawing.getStrokes().get(0).getPoints().get(0).x + 2, "Drawing display uses saved offset");
        check(((CanvasState.DrawnImage) canvas.getState().getLayers().get(1)).getImage().getRGB(0, 0) == 0xFF0000FF, "Image above drawing in render order");
        Project previous = restored;
        session.clear();
        int successes = opens.success;
        open.execute(new OpenProjectInputData(project.getId()));
        check(opens.errors == 1 && opens.success == successes, "Logged-out Open rejected");
        check(reopened.getCurrentProject() == previous, "Authentication failure preserves current project");
        session.setCurrentUser(user);
        open.execute(new OpenProjectInputData(""));
        open.execute(new OpenProjectInputData("missing"));
        check(opens.errors == 3, "Blank and missing ID rejected");
        check(reopened.getCurrentProject() == previous, "Missing project preserves current project");
        Path corrupt = directory.resolve("local_data/broken.csv").toAbsolutePath();
        Files.write(corrupt, Arrays.asList("PROJECT,broken,Broken,false", "CANVAS,24,20,#FFFFFF", "DRAWING,incomplete"));
        Files.write(index, Arrays.asList("broken,Broken," + corrupt), StandardOpenOption.APPEND);
        open.execute(new OpenProjectInputData("broken"));
        check(opens.errors == 4, "Corrupt file reports failure");
        check(reopened.getCurrentProject() == previous && reopened.getProject("broken") == null, "Partial project is never installed");
        canvas.getState().addDrawnStroke("old", "old-stroke", "#000000", 1, Arrays.asList(new java.awt.geom.Point2D.Double(1, 1)));
        Project second = new Project("Second");
        initial.setCurrentProject(second);
        save.execute(new SaveProjectInputData(second.getId()));
        open.execute(new OpenProjectInputData(second.getId()));
        check(reopened.getCurrentProject().getId().equals(second.getId()), "Switches to second project");
        check(canvas.getState().getLayers().stream().noneMatch(layer -> layer instanceof CanvasState.DrawnDrawing), "Previous project's display strokes cleared");
        check(canvas.getState().getLayers().isEmpty(), "Previous project's display images cleared");
        restored.setName("Changed");
        reopened.markDirty(restored.getId());
        open.execute(new OpenProjectInputData(restored.getId()));
        check(reopened.getCurrentProject() == restored && restored.getName().equals("Changed"), "Reopening a loaded project preserves in-memory changes");
        check(reopened.needsSaving(restored.getId()), "Reopening loaded project does not clear dirty flag");
        Path backup = index.resolveSibling("index-backup.csv");
        Files.move(index, backup);
        Files.createDirectory(index);
        Saves fail = new Saves();
        new SaveProjectInteractor(reopened, fail).execute(new SaveProjectInputData(restored.getId()));
        check(fail.errors == 1 && fail.success == 0, "Unwritable bank reports save failure");
        check(reopened.needsSaving(restored.getId()), "Save failure preserves dirty state");
        Files.delete(index); Files.move(backup, index);
        SavedProjectsDataAccess createAccess = new SavedProjectsDataAccess(index);
        int[] created = {0};
        CreateProjectOutputBoundary createOutput = new CreateProjectOutputBoundary() {
            public void prepareSuccessView(CreateProjectOutputData data) { created[0]++; }
            public void prepareFailView(String error) { created[0]--; }
        };
        CreateProjectInteractor create = new CreateProjectInteractor(createAccess, createOutput, session);
        create.execute(new CreateProjectInputData("Created", 15, 12));
        check(created[0] == 1 && createAccess.getCurrentProject().getCanvas().getWidth() == 15, "Create uses shared workspace DAO");
        session.clear();
        create.execute(new CreateProjectInputData("Denied", 15, 12));
        check(created[0] == 0 && createAccess.getCurrentProject().getName().equals("Created"), "Create blocks logged-out session");
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            CanvasViewModel uiCanvas = new CanvasViewModel();
            uiCanvas.getState().setCanvasWidth(800);
            uiCanvas.getState().setCanvasHeight(600);
            uiCanvas.getState().setCanvasColour(java.awt.Color.WHITE);
            FreeDrawViewModel uiDraw = new FreeDrawViewModel();
            HomeViewModel uiHome = new HomeViewModel();
            ViewManagerModel uiViews = new ViewManagerModel();
            view.HomeView homeView = new view.HomeView(uiHome);
            view.CanvasView canvasView = new view.CanvasView(uiCanvas, uiDraw, new interface_adapter.draw_shape.DrawShapeViewModel(), new interface_adapter.colour_palette.ColourPaletteViewModel(), new interface_adapter.search_for_image.SearchForImageViewModel(), views);
            ViewManager manager = new ViewManager(uiViews);
            manager.addView(HomeViewModel.VIEW_NAME, homeView);
            manager.addView(CanvasViewModel.VIEW_NAME, canvasView);
            uiViews.setState(HomeViewModel.VIEW_NAME);
            uiViews.notifyViewChanged();
            check(homeView.isVisible(), "Home card initially visible without null-user crash");
            OpenProjectPresenter uiPresenter = new OpenProjectPresenter(uiHome, uiCanvas, uiDraw, uiViews);
            uiPresenter.prepareProjectListView(Arrays.asList(new SavedProjectSummary(project.getId(), project.getName())));
            uiPresenter.prepareSuccessView(new OpenProjectOutputData(restored));
            check(canvasView.isVisible() && !homeView.isVisible(), "Real CardLayout switches Home to Canvas");
            check(uiCanvas.getState().getCanvasWidth() == 24, "Existing Canvas receives restored dimensions");
            check(uiCanvas.getState().getLayerNames().size() == 3, "Existing Canvas receives restored layer list");
            double alpha = uiCanvas.getState().getLayers().get(0).getTransparency();
            check(alpha == 0.5, "Drawing display preserves saved transparency");
        });
    }
    @org.junit.jupiter.api.Test
    void reopenedProjectsRemainEditableWithCurrentCanvasStructure() throws Exception {
        SavedProjectsDataAccess store = new SavedProjectsDataAccess(directory.resolve("local_data/shapes.csv"));
        Project project = new Project("Shape and stroke integration");
        Shape shape = new Shape("Circle", ShapeType.CIRCLE, "#123456", 2, 35);
        shape.setPosition(12, 14);
        shape.adjustTransparency(0.4);
        project.getCanvas().addLayer(shape);
        Drawing ink = new Drawing("Ink");
        Stroke stroke = new Stroke("#FF0000", 2);
        stroke.addPoint(3, 4);
        ink.addStroke(stroke);
        project.getCanvas().addLayer(ink);
        store.setCurrentProject(project);
        store.writeProject(project);
        SavedProjectsDataAccess reader = new SavedProjectsDataAccess(directory.resolve("local_data/shapes.csv"));
        Project loaded = reader.loadSavedProject(project.getId());
        Shape restored = (Shape) loaded.getCanvas().getLayers().get(0);
        check(restored.getLayerId().equals(shape.getLayerId()), "Shape ID survives Save/Open");
        check(restored.getType() == ShapeType.CIRCLE && restored.getSize() == 35,
                "Shape geometry survives Save/Open");
        check(restored.getX() == 12 && restored.getY() == 14 && restored.getTransparency() == 0.4,
                "Shape position and transparency survive Save/Open");
        CanvasViewModel canvas = new CanvasViewModel();
        FreeDrawViewModel free = new FreeDrawViewModel();
        OpenProjectPresenter presenter = new OpenProjectPresenter(new HomeViewModel(), canvas, free,
                new ViewManagerModel());
        presenter.display(new OpenProjectOutputData(loaded));
        check(canvas.getState().getLayers().get(0) instanceof CanvasState.DrawnShape,
                "Open retains shape display data for Select tool");
        Drawing restoredInk = (Drawing) loaded.getCanvas().getLayers().get(1);
        CanvasState.DrawnDrawing displayed = (CanvasState.DrawnDrawing) canvas.getState().getLayers().get(1);
        check(displayed.getStrokes().get(0).getStrokeId().equals(restoredInk.getStrokes().get(0).getStrokeId()),
                "Open keeps stroke IDs for Select tool");
        reader.setCurrentProject(loaded);
        EditHistory editHistory = new EditHistory();
        new use_case.free_draw.FreeDrawInteractor(reader,
                new interface_adapter.free_draw.FreeDrawPresenter(free, canvas), editHistory)
                .execute(new use_case.free_draw.FreeDrawInputData(restoredInk.getLayerId(), "#000000", 2,
                        Arrays.asList(new java.awt.geom.Point2D.Double(5, 6))));
        check(displayed.getStrokes().size() == 2 && restoredInk.getStrokes().size() == 2,
                "Drawing continues on reopened layer without duplicate or invalid display type");
        restoredInk.toggleLayer();
        presenter.display(new OpenProjectOutputData(loaded));
        check(!canvas.getState().findLayer(restoredInk.getLayerId()).isVisible(),
                "Open preserves hidden drawing visibility in shared CanvasState");
    }

}
