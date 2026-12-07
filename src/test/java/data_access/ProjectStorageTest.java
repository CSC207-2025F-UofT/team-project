package data_access;

import entity.Image;
import entity.Layer;
import entity.Project;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ProjectStorageTest {
    @TempDir
    Path directory;

    @Test
    void homeListOmitsDeletedProjectFilesEvenWhenProjectIsCached() throws IOException {
        Path index = directory.resolve("projects.csv");
        SavedProjectsDataAccess projects = new SavedProjectsDataAccess(index);
        Project missing = new Project("Deleted");
        Project available = new Project("Available");
        projects.writeProject(missing);
        projects.writeProject(available);
        projects.setCurrentProject(missing);
        Path deletedFile = Path.of(Files.readAllLines(index).get(0).split(",", 3)[2]);
        Files.delete(deletedFile);

        assertEquals(1, projects.listSavedProjects().size());
        assertEquals(available.getId(), projects.listSavedProjects().get(0).getId());
        assertSame(missing, projects.getCurrentProject(), "Refreshing the list must not discard cached edits");
        assertEquals(2, Files.readAllLines(index).size(), "Listing must not rewrite the project bank");
    }

    @Test
    void homeListRejectsDirectoriesInPlaceOfProjectFiles() throws IOException {
        Path index = directory.resolve("projects.csv");
        SavedProjectsDataAccess projects = new SavedProjectsDataAccess(index);
        projects.writeProject(new Project("Not a file anymore"));
        Path savedFile = Path.of(Files.readAllLines(index).get(0).split(",", 3)[2]);
        Files.delete(savedFile);
        Files.createDirectory(savedFile);

        assertTrue(projects.listSavedProjects().isEmpty());
    }

    @Test
    void failedWriterRemovesPartiallyWrittenImages() throws IOException {
        Path index = directory.resolve("projects.csv");
        SavedProjectsDataAccess projects = new SavedProjectsDataAccess(index);
        Project project = projectWithImage();
        // The image PNG is written before the unsupported layer makes the writer fail.
        project.getCanvas().addLayer(new Layer("Unsupported") { });

        assertThrows(IOException.class, () -> projects.writeProject(project));
        assertFalse(Files.exists(index));
        assertTrue(snapshotFiles().isEmpty(), "No failed save directory or image should remain");
    }

    @Test
    void failedIndexUpdateCleansOnlyNewSnapshotAndPreservesPreviousSave() throws IOException {
        Path index = directory.resolve("projects.csv");
        SavedProjectsDataAccess projects = new SavedProjectsDataAccess(index);
        Project project = projectWithImage();
        projects.writeProject(project);
        byte[] previousIndex = Files.readAllBytes(index);
        Set<Path> previousSnapshots = snapshotFiles();
        Path backup = directory.resolve("backup.csv");
        Files.move(index, backup);
        Files.createDirectory(index);

        project.setName("New changes");
        assertThrows(IOException.class, () -> projects.writeProject(project));

        assertEquals(previousSnapshots, snapshotFiles());
        assertArrayEquals(previousIndex, Files.readAllBytes(backup));
        try (Stream<Path> entries = Files.list(directory)) {
            assertFalse(entries.anyMatch(path -> path.getFileName().toString().endsWith(".tmp")));
        }
        Files.delete(index);
        Files.move(backup, index);
        Project restored = new SavedProjectsDataAccess(index).loadSavedProject(project.getId());
        assertEquals("Original", restored.getName());
        assertEquals(0xFF123456, ((Image) restored.getCanvas().getLayers().get(0))
                .getEditedImage().getRGB(0, 0));
    }

    private Project projectWithImage() {
        Project project = new Project("Original");
        BufferedImage pixels = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        pixels.setRGB(0, 0, 0xFF123456);
        project.getCanvas().addLayer(new Image(project.getId(), "Image", 0, 0, "unused.png", pixels));
        return project;
    }

    private Set<Path> snapshotFiles() throws IOException {
        try (Stream<Path> paths = Files.walk(directory.resolve("snapshots"))) {
            return paths.filter(path -> !path.equals(directory.resolve("snapshots")))
                    .collect(Collectors.toSet());
        }
    }
}
