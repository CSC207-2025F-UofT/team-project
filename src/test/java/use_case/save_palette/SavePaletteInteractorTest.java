package use_case.save_palette;

import entity.Project;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SavePaletteInteractorTest {

    private static class OutputRecorder implements SavePaletteOutputBoundary {
        SavePaletteOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(SavePaletteOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    private static class InMemoryProjectDataAccessObject implements SavePaletteDataAccessInterface {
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

    @Test
    void successTest() {
        List<String> colours = List.of("#112233", "#445566", "#778899");
        SavePaletteInputData inputData = new SavePaletteInputData("#112233", "analogic", colours);
        Project project = new Project("Palette Project");
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        SavePaletteInputBoundary interactor = new SavePaletteInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals(colours, recorder.success.getColours());
        assertNull(recorder.failure);
        assertEquals(colours, project.getPalette().getColours());
        assertEquals("#112233", project.getPalette().getBaseColour());
        assertEquals("analogic", project.getPalette().getSchemeType());
        assertEquals(1, projectRepository.saveCount);
    }

    @Test
    void successUppercasesColoursTest() {
        SavePaletteInputData inputData = new SavePaletteInputData("#abcdef", "quad",
                List.of("#abcdef", "#00ff7f"));
        Project project = new Project("Palette Project");
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        SavePaletteInputBoundary interactor = new SavePaletteInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals(List.of("#ABCDEF", "#00FF7F"), recorder.success.getColours());
        assertNull(recorder.failure);
        assertEquals("#ABCDEF", project.getPalette().getBaseColour());
    }

    @Test
    void successReplacesOldPaletteTest() {
        Project project = new Project("Palette Project");
        project.setPalette(List.of("#111111", "#222222"));

        SavePaletteInputData inputData = new SavePaletteInputData("#FF0000", "complement",
                List.of("#FF0000", "#00FFFF"));
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        SavePaletteInputBoundary interactor = new SavePaletteInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertEquals(List.of("#FF0000", "#00FFFF"), project.getPalette().getColours());
    }

    @Test
    void failureNoProjectTest() {
        SavePaletteInputData inputData = new SavePaletteInputData("#FF0000", "triad", List.of("#FF0000"));
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(null);
        OutputRecorder recorder = new OutputRecorder();

        SavePaletteInputBoundary interactor = new SavePaletteInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("No project is open.", recorder.failure);
        assertEquals(0, projectRepository.saveCount);
    }

    @Test
    void failureNoColoursTest() {
        SavePaletteInputData inputData = new SavePaletteInputData("#FF0000", "triad", new ArrayList<>());
        Project project = new Project("Palette Project");
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        SavePaletteInputBoundary interactor = new SavePaletteInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Generate a palette before saving it.", recorder.failure);
        assertEquals(0, projectRepository.saveCount);
        assertTrue(project.getPalette().isEmpty());
    }

    @Test
    void failureInvalidColourTest() {
        SavePaletteInputData inputData = new SavePaletteInputData("#FF0000", "triad",
                List.of("#FF0000", "blue"));
        Project project = new Project("Palette Project");
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        SavePaletteInputBoundary interactor = new SavePaletteInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Colour must be a hex string like #FF0000", recorder.failure);
        assertEquals(0, projectRepository.saveCount);
        assertTrue(project.getPalette().isEmpty());
    }

    @Test
    void failureBlankSchemeTest() {
        SavePaletteInputData inputData = new SavePaletteInputData("#FF0000", " ", List.of("#FF0000"));
        Project project = new Project("Palette Project");
        InMemoryProjectDataAccessObject projectRepository = new InMemoryProjectDataAccessObject(project);
        OutputRecorder recorder = new OutputRecorder();

        SavePaletteInputBoundary interactor = new SavePaletteInteractor(projectRepository, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Scheme type cannot be empty", recorder.failure);
        assertEquals(0, projectRepository.saveCount);
    }
}
