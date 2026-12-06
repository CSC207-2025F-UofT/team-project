package save_project;

import data_access.*;
import entity.Project;
import use_case.create_project.CreateProjectDataAccessInterface;
import use_case.free_draw.FreeDrawDataAccessInterface;
import use_case.save_project.*;
import java.nio.file.*;

/** Verifies shared DAO state and persistent Save/Open behavior. */
public class SaveProjectTest {
    @org.junit.jupiter.api.io.TempDir
    Path directory;
    private static void check(boolean condition, String message) {
        org.junit.jupiter.api.Assertions.assertTrue(condition, message);
    }
    private static class Presenter implements SaveProjectOutputBoundary {
        int writes;
        int skipped;
        public void prepareSuccessView(SaveProjectOutputData data) {
            if (data.isSaved()) writes++; else skipped++;
        }
        public void prepareFailView(String message) { throw new AssertionError(message); }
    }
    @org.junit.jupiter.api.Test
    void saveSharesDirtyStateAndPersistsEditsAcrossReopening() throws Exception {
        InMemoryProjectDataAccessObject memory = new InMemoryProjectDataAccessObject();
        CreateProjectDataAccessInterface create = memory;
        FreeDrawDataAccessInterface draw = memory;
        Project project = new Project("First name");
        create.setCurrentProject(project);
        check(draw.getCurrentProject() == project, "Create and Draw share current project");

        Path index = directory.resolve("custom-store/bank.csv");
        check(!Files.exists(index), "Requires a fresh working directory");
        SavedProjectsDataAccess projects = new SavedProjectsDataAccess(index);
        projects.setCurrentProject(project);
        SaveProjectDataAccessInterface access = projects;
        Presenter presenter = new Presenter();
        SaveProjectInteractor interactor = new SaveProjectInteractor(access, presenter);
        SaveProjectInputData input = new SaveProjectInputData(project.getId());
        interactor.execute(input);
        check(presenter.writes == 1 && !access.needsSaving(project.getId()), "First save marks project clean");
        check(Files.exists(index), "Save uses the same configured index as Open");
        interactor.execute(input);
        check(presenter.skipped == 1, "Unchanged second save is skipped");
        project.setName("Changed name");
        access.markDirty(project.getId());
        check(access.needsSaving(project.getId()), "Dirty marking is available through interface");
        interactor.execute(input);
        check(presenter.writes == 2, "Save after edit is not skipped");
        SavedProjectsDataAccess reopened = new SavedProjectsDataAccess(index);
        Project restored = reopened.loadSavedProject(project.getId());
        check(restored.getName().equals("Changed name"), "Second save persists the edit");
        check(!reopened.needsSaving(project.getId()), "Freshly loaded project is clean");
        project.setName("DAO edit");
        projects.save(project);
        check(access.needsSaving(project.getId()), "Editing DAO save marks shared project dirty");
        access.markSaved(project.getId());
        SaveProjectDataAccessInterface legacy = new SaveProjectDataAccess(projects);
        check(!legacy.needsSaving(project.getId()), "Compatibility adapter shares clean state");
        legacy.markDirty(project.getId());
        check(access.needsSaving(project.getId()), "Compatibility adapter shares dirty state");
        access.markSaved(project.getId());
        projects.setCurrentProject(project);
        check(!access.needsSaving(project.getId()), "Selecting current project does not dirty it");
        access.markDirty(project.getId());
        check(projects.loadSavedProject(project.getId()) == project, "Reopen retains cached project");
        check(access.needsSaving(project.getId()), "Cached reopen retains unsaved changes");
        projects.unloadProject(project.getId());
        check(projects.getCurrentProject() == null, "Unloading clears current project");
    }
}
