package data_access;

import entity.Project;
import use_case.LoadedProjectDataAccessInterface;
import use_case.save_project.SaveProjectDataAccessInterface;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SaveProjectDataAccess
        implements SaveProjectDataAccessInterface {

    private final LoadedProjectDataAccessInterface loadedProjects;
    private final ProjectFileWriter writer = new ProjectFileWriter();

    private final Set<String> cleanProjectIds = new HashSet<>();

    private final Path root = Paths.get("local_data");
    private final Path index = root.resolve("projects.csv");

    public SaveProjectDataAccess(
            LoadedProjectDataAccessInterface loadedProjects) {
        this.loadedProjects = loadedProjects;
    }

    @Override
    public Project getProject(String projectId) {
        return loadedProjects.getProject(projectId);
    }

    @Override
    public boolean needsSaving(String projectId) {
        return !cleanProjectIds.contains(projectId);
    }

    @Override
    public void markSaved(String projectId) {
        cleanProjectIds.add(projectId);
    }

    public void markDirty(String projectId) {
        cleanProjectIds.remove(projectId);
    }

    @Override
    public void writeProject(Project project) throws IOException {
        Path snapshots = root.resolve("snapshots");
        Files.createDirectories(snapshots);

        Path directory = Files.createTempDirectory(
                snapshots, "save-"
        );

        Path projectFile = writer.write(project, directory);

        updateIndex(project, projectFile);
    }

    private void updateIndex(Project project, Path projectFile)
            throws IOException {
        List<String> rows = new ArrayList<>();

        if (Files.exists(index)) {
            for (String line : Files.readAllLines(
                    index, StandardCharsets.UTF_8)) {

                if (line.isBlank()) {
                    continue;
                }

                String[] columns = line.split(",", -1);

                if (columns.length != 3) {
                    throw new IOException(
                            "Invalid project bank entry."
                    );
                }

                if (!columns[0].equals(project.getId())) {
                    rows.add(line);
                }
            }
        }

        rows.add(
                project.getId()
                        + ","
                        + project.getName()
                        + ","
                        + projectFile
        );

        Path temporaryIndex = Files.createTempFile(
                root, "projects-", ".tmp"
        );

        try {
            Files.write(
                    temporaryIndex,
                    rows,
                    StandardCharsets.UTF_8
            );

            Files.move(
                    temporaryIndex,
                    index,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } finally {
            Files.deleteIfExists(temporaryIndex);
        }
    }
}
