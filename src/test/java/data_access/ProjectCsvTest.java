package data_access;

import entity.Drawing;
import entity.Project;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProjectCsvTest {
    @TempDir
    Path directory;

    @ParameterizedTest
    @ValueSource(strings = {"My \"Collage\"", "\"Collage\"", "My, \"Collage\"",
            "Two \"\" quotes", "Plain name", "名字"})
    void quotedNamesAndPathsSurviveSaveAndOpen(String name) throws IOException {
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        String folderName = isWindows ? "storage, 'quoted'" : "storage, \"quoted\"";
        Path index = directory.resolve(folderName).resolve("projects.csv");
        SavedProjectsDataAccess writer = new SavedProjectsDataAccess(index);
        Project original = new Project(name);
        original.getPalette().setName(name);
        original.getCanvas().addLayer(new Drawing(name));
        writer.writeProject(original);

        // A fresh DAO forces a disk read instead of returning the in-memory project.
        SavedProjectsDataAccess reader = new SavedProjectsDataAccess(index);
        assertEquals(name, reader.listSavedProjects().get(0).getName());
        Project restored = reader.loadSavedProject(original.getId());
        assertEquals(original.getId(), restored.getId());
        assertEquals(name, restored.getName());
        assertEquals(name, restored.getPalette().getName());
        assertEquals(name, restored.getCanvas().getLayers().get(0).getName());
    }

    @Test
    void savingAgainUpdatesQuotedIndexEntryAndPreservesOtherProjects() throws IOException {
        Path index = directory.resolve("projects.csv");
        SavedProjectsDataAccess writer = new SavedProjectsDataAccess(index);
        Project first = new Project("First, \"project\"");
        Project second = new Project("Second, \"project\"");
        writer.writeProject(first);
        writer.writeProject(second);
        first.setName("Renamed, \"first\"");
        writer.writeProject(first);

        SavedProjectsDataAccess reader = new SavedProjectsDataAccess(index);
        assertEquals(2, reader.listSavedProjects().size());
        assertEquals(first.getName(), reader.loadSavedProject(first.getId()).getName());
        assertEquals(second.getName(), reader.loadSavedProject(second.getId()).getName());
    }

    @Test
    void existingPlainCsvRecordsRemainReadable() throws IOException {
        Path project = directory.resolve("legacy.csv");
        Files.writeString(project, "PROJECT,legacy-id,Legacy project,false\n"
                + "CANVAS,800,600,#FFFFFF\n", StandardCharsets.UTF_8);
        Path index = directory.resolve("projects.csv");
        Files.writeString(index, "legacy-id,Legacy project," + project + "\n", StandardCharsets.UTF_8);

        SavedProjectsDataAccess reader = new SavedProjectsDataAccess(index);
        assertEquals("Legacy project", reader.loadSavedProject("legacy-id").getName());
        Project next = new Project("New, \"project\"");
        reader.writeProject(next);
        assertEquals(2, new SavedProjectsDataAccess(index).listSavedProjects().size());
    }

    @Test
    void lineBreaksAreRejectedBeforePublishingAnIndexEntry() throws IOException {
        Path index = directory.resolve("projects.csv");
        SavedProjectsDataAccess writer = new SavedProjectsDataAccess(index);
        assertThrows(IOException.class, () -> writer.writeProject(new Project("Two\nlines")));
        assertFalse(Files.exists(index));
        try (java.util.stream.Stream<Path> snapshots = Files.list(directory.resolve("snapshots"))) {
            assertEquals(0, snapshots.count(), "Rejected text must not leave a failed snapshot directory");
        }
    }
}
