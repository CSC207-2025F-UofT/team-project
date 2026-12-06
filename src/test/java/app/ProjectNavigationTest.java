package app;

import data_access.SavedProjectsDataAccess;
import entity.Project;
import interface_adapter.ViewManagerModel;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.open_project.OpenProjectController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.open_project.OpenProjectInputBoundary;
import use_case.open_project.OpenProjectInputData;
import use_case.save_project.SaveProjectInputData;
import use_case.save_project.SaveProjectInteractor;
import use_case.save_project.SaveProjectOutputBoundary;
import use_case.save_project.SaveProjectOutputData;

import javax.swing.JOptionPane;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

import static org.junit.jupiter.api.Assertions.*;

class ProjectNavigationTest {
    @TempDir
    Path directory;
    private final ViewManagerModel views = new ViewManagerModel();
    private final AtomicInteger refreshes = new AtomicInteger();
    private final AtomicInteger saveErrors = new AtomicInteger();
    private final OpenProjectController open = new OpenProjectController(new OpenProjectInputBoundary() {
        @Override public void refreshProjects() { refreshes.incrementAndGet(); }
        @Override public void execute(OpenProjectInputData input) { fail("Home must not open another project"); }
    });

    @ParameterizedTest
    @ValueSource(ints = {JOptionPane.CANCEL_OPTION, JOptionPane.CLOSED_OPTION})
    void cancellingHomeKeepsCanvasAndUnsavedChanges(int answer) {
        SavedProjectsDataAccess projects = store();
        Project edited = new Project("Unsaved");
        projects.setCurrentProject(edited);
        goHome(projects, id -> fail("Cancel must not save"), () -> answer);

        assertEquals(CanvasViewModel.VIEW_NAME, views.getCurrentViewName());
        assertEquals(0, refreshes.get());
        assertSame(edited, projects.getCurrentProject());
        assertTrue(projects.needsSaving(edited.getId()));
    }

    @Test
    void savingBeforeHomePersistsChangesAndNavigates() throws IOException {
        SavedProjectsDataAccess projects = store();
        Project edited = new Project("Save me");
        projects.setCurrentProject(edited);
        goHome(projects, saver(projects), () -> JOptionPane.YES_OPTION);

        assertEquals(HomeViewModel.VIEW_NAME, views.getCurrentViewName());
        assertEquals(1, refreshes.get());
        assertFalse(projects.needsSaving(edited.getId()));
        assertEquals("Save me", store().loadSavedProject(edited.getId()).getName());
        assertEquals(0, saveErrors.get());
    }

    @Test
    void saveFailurePreventsHomeAndKeepsEdits() throws IOException {
        Files.createDirectory(directory.resolve("projects.csv"));
        SavedProjectsDataAccess projects = store();
        Project edited = new Project("Keep my changes");
        projects.setCurrentProject(edited);
        goHome(projects, saver(projects), () -> JOptionPane.YES_OPTION);

        assertEquals(CanvasViewModel.VIEW_NAME, views.getCurrentViewName());
        assertEquals(0, refreshes.get());
        assertSame(edited, projects.getCurrentProject());
        assertTrue(projects.needsSaving(edited.getId()));
        assertEquals(1, saveErrors.get());
    }

    @Test
    void discardBeforeHomeReopensLastSavedVersionInsteadOfCachedEdits() throws IOException {
        SavedProjectsDataAccess projects = store();
        Project edited = new Project("Saved version");
        projects.setCurrentProject(edited);
        projects.writeProject(edited);
        projects.markSaved(edited.getId());
        edited.setName("Unsaved version");
        projects.markDirty(edited.getId());
        goHome(projects, id -> fail("Discard must not save"), () -> JOptionPane.NO_OPTION);

        assertEquals(HomeViewModel.VIEW_NAME, views.getCurrentViewName());
        assertNull(projects.getCurrentProject());
        assertFalse(projects.containsProject(edited.getId()));
        assertEquals("Saved version", projects.loadSavedProject(edited.getId()).getName());
    }

    @Test
    void discardNewProjectDoesNotCreateASavedEntry() {
        SavedProjectsDataAccess projects = store();
        Project edited = new Project("Never saved");
        projects.setCurrentProject(edited);
        goHome(projects, id -> fail("Discard must not save"), () -> JOptionPane.NO_OPTION);

        assertEquals(HomeViewModel.VIEW_NAME, views.getCurrentViewName());
        assertNull(projects.getCurrentProject());
        assertFalse(projects.containsProject(edited.getId()));
        assertFalse(Files.exists(directory.resolve("projects.csv")));
    }

    @Test
    void cleanProjectGoesHomeWithoutPrompting() {
        SavedProjectsDataAccess projects = store();
        Project project = new Project("Clean");
        projects.setCurrentProject(project);
        projects.markSaved(project.getId());
        goHome(projects, id -> fail("Clean project must not save again"),
                () -> { throw new AssertionError("Clean project must not prompt"); });

        assertEquals(HomeViewModel.VIEW_NAME, views.getCurrentViewName());
        assertEquals(1, refreshes.get());
    }

    @Test
    void emptyWorkspaceGoesHomeWithoutPrompting() {
        goHome(store(), id -> fail("No project to save"),
                () -> { throw new AssertionError("Empty workspace must not prompt"); });
        assertEquals(HomeViewModel.VIEW_NAME, views.getCurrentViewName());
    }

    private SavedProjectsDataAccess store() {
        return new SavedProjectsDataAccess(directory.resolve("projects.csv"));
    }

    private void goHome(SavedProjectsDataAccess projects, Consumer<String> save, IntSupplier answer) {
        views.setState(CanvasViewModel.VIEW_NAME);
        ProjectWorkbenchMain.showHomeIfAllowed(
                () -> ProjectWorkbenchMain.canLeaveProject(projects, save, answer), open, views);
    }

    private Consumer<String> saver(SavedProjectsDataAccess projects) {
        SaveProjectInteractor interactor = new SaveProjectInteractor(projects, new SaveProjectOutputBoundary() {
            @Override public void prepareSuccessView(SaveProjectOutputData output) { }
            @Override public void prepareFailView(String message) { saveErrors.incrementAndGet(); }
        });
        return id -> interactor.execute(new SaveProjectInputData(id));
    }
}
