package data_access;

import entity.*;
import use_case.LoadedProjectDataAccessInterface;
import use_case.create_project.CreateProjectDataAccessInterface;
import use_case.draw_shape.DrawShapeDataAccessInterface;
import use_case.free_draw.FreeDrawDataAccessInterface;
import use_case.move_shape.MoveShapeDataAccessInterface;
import use_case.move_stroke.MoveStrokeDataAccessInterface;
import use_case.open_project.OpenProjectDataAccessInterface;
import use_case.save_palette.SavePaletteDataAccessInterface;
import use_case.save_project.SaveProjectDataAccessInterface;
import use_case.manage_layers.ManageLayersDataAccessInterface;
import use_case.publish_project.LocalDataAccessInterface;
import use_case.open_project.SavedProjectSummary;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SavedProjectsDataAccess implements LocalDataAccessInterface,
        LoadedProjectDataAccessInterface, ManageLayersDataAccessInterface,
        SaveProjectDataAccessInterface,
        CreateProjectDataAccessInterface,
        FreeDrawDataAccessInterface,
        OpenProjectDataAccessInterface,
        DrawShapeDataAccessInterface,
        MoveShapeDataAccessInterface,
        MoveStrokeDataAccessInterface,
        SavePaletteDataAccessInterface {
    private final Path indexPath;
    private final ProjectFileWriter writer = new ProjectFileWriter();
    private final Set<String> cleanProjectIds = new HashSet<>();
    private Project currentProject;

    @Override public Project getCurrentProject() { return currentProject; }
    @Override public void setCurrentProject(Project project) {
        currentProject = project;
        // Selecting a cached project must not change whether it needs saving.
        if (project != null) { loadedProjects.put(project.getId(), project); }
    }
    @Override public void save(Project project) { saveProject(project); }
    @Override public boolean needsSaving(String projectId) { return !cleanProjectIds.contains(projectId); }
    @Override public void markSaved(String projectId) { cleanProjectIds.add(projectId); }
    @Override public void markDirty(String projectId) { cleanProjectIds.remove(projectId); }

    private final Map<String, Project> loadedProjects = new HashMap<>();
    private Project currentProject;

    public SavedProjectsDataAccess() { this(Paths.get("local_data/projects.csv")); }
    public SavedProjectsDataAccess(Path indexPath) { this.indexPath = indexPath; }

    @Override
    public Project findProject(String projectId) {
        try { return loadSavedProject(projectId); }
        catch (IOException exception) {
            throw new UncheckedIOException("Could not read project.", exception);
        }
    }

    public List<SavedProjectSummary> listSavedProjects() throws IOException {
        List<SavedProjectSummary> result = new ArrayList<>();
        for (String[] entry : readIndex()) {
            if (Files.isRegularFile(Paths.get(entry[2]))) {
                result.add(new SavedProjectSummary(entry[0], entry[1]));
            }
        }
        return result;
    }

    public Project loadSavedProject(String projectId) throws IOException {
        if (containsProject(projectId)) { return getProject(projectId); }
        for (String[] entry : readIndex()) {
            if (entry[0].equals(projectId)) {
                Project project = readProjectFromFile(entry[2]);
                if (!projectId.equals(project.getId())) {
                    throw new IOException("Project ID does not match its bank entry.");
                }
                saveProject(project);
                markSaved(projectId);
                return project;
            }
        }
        return null;
    }

    private List<String[]> readIndex() throws IOException {
        List<String[]> result = new ArrayList<>();
        if (!Files.exists(indexPath)) { return result; }
        Set<String> ids = new HashSet<>();
        for (String line : Files.readAllLines(indexPath, StandardCharsets.UTF_8)) {
            if (line.isBlank()) { continue; }
            String[] columns = parseRow(line);
            if (columns.length != 3 || columns[0].isBlank() || columns[2].isBlank()
                    || !ids.add(columns[0])) {
                throw new IOException("Invalid or duplicate project bank entry.");
            }
            result.add(columns);
        }
        return result;
    }

    private Project readProjectFromFile(String filePath) throws IOException {
        Project project = null;
        Drawing currentDrawing = null;
        boolean canvasFound = false;
        Set<String> layerIds = new HashSet<>();
        int lineNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) { continue; }
                String[] col = parseRow(line);
                String type = col[0];
                if (type.equals("PROJECT")) {
                    require(col, 4);
                    if (project != null || col[1].isBlank() || col[2].isBlank()) {
                        throw new IOException("Invalid project header.");
                    }
                    strictBoolean(col[3]);
                    project = getProjectRowInfo(col);
                } else {
                    if (project == null) { throw new IOException("Missing project header."); }
                    switch (type) {
                        case "CANVAS":
                            require(col, 4);
                            if (canvasFound) { throw new IOException("Duplicate canvas."); }
                            project.setCanvas(getCanvasRowInfo(col));
                            canvasFound = true;
                            break;
                        case "PALETTE":
                            require(col, 5);
                            getPaletteRowInfo(project, col);
                            break;
                        case "DRAWING":
                        case "SHAPE":
                        case "IMAGE":
                            require(col, type.equals("IMAGE") ? 8 : type.equals("SHAPE") ? 11 : 7);
                            if (col[1].isBlank() || !layerIds.add(col[1])) {
                                throw new IOException("Invalid or duplicate layer ID.");
                            }
                            strictBoolean(col[3]);
                            double alpha = Double.parseDouble(col[6]);
                            if (!Double.isFinite(alpha) || alpha < 0 || alpha > 1) {
                                throw new IOException("Invalid layer transparency.");
                            }
                            if (type.equals("DRAWING")) {
                                currentDrawing = getDrawingRowInfo(col, project);
                            } else if (type.equals("SHAPE")) {
                                currentDrawing = null;
                                Shape shape = new Shape(col[1], col[2], Integer.parseInt(col[4]),
                                        Integer.parseInt(col[5]), ShapeType.valueOf(col[7]), col[8],
                                        Double.parseDouble(col[9]), Double.parseDouble(col[10]));
                                if (!Boolean.parseBoolean(col[3])) { shape.toggleLayer(); }
                                shape.adjustTransparency(alpha);
                                project.getCanvas().addLayer(shape);
                            } else {
                                currentDrawing = null;
                                project.getCanvas().addLayer(getImageRowInfo(col));
                            }
                            break;
                        case "STROKE":
                            require(col, 4);
                            if (currentDrawing == null) { throw new IOException("Stroke has no drawing layer."); }
                            double strokeWidth = Double.parseDouble(col[2]);
                            if (!Double.isFinite(strokeWidth) || strokeWidth <= 0 || strokeWidth > Float.MAX_VALUE) {
                                throw new IOException("Invalid stroke width.");
                            }
                            Stroke stroke = getStrokeRowInfo(col);
                            for (java.awt.geom.Point2D.Double point : stroke.getPoints()) {
                                if (!Double.isFinite(point.x) || !Double.isFinite(point.y)) {
                                    throw new IOException("Invalid stroke point.");
                                }
                            }
                            currentDrawing.addStroke(stroke);
                            break;
                        default: throw new IOException("Unknown record: " + type);
                    }
                }
            }
        } catch (IllegalArgumentException | IndexOutOfBoundsException exception) {
            throw new IOException("Invalid project data near line " + lineNumber + ".", exception);
        }
        if (project == null || !canvasFound) { throw new IOException("Incomplete project file."); }
        return project;
    }

    @Override
    public void setCurrentProject(Project project) {
        this.currentProject = project;
        if (project != null) {
            loadedProjects.put(project.getId(), project);
        }
    }

    @Override
    public Project getCurrentProject() {
        return currentProject;
    }

    private static void require(String[] row, int size) throws IOException {
        if (row.length != size) { throw new IOException("Wrong number of columns."); }
    }
    private static void strictBoolean(String value) throws IOException {
        if (!value.equals("true") && !value.equals("false")) {
            throw new IOException("Invalid boolean value.");
        }
    }
    // Accept both the Save writer's plain fields and existing quoted CSV fields.
    private static String[] parseRow(String line) throws IOException {
        List<String> result = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closed = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"'); i++;
                } else if (c == '"') { quoted = false; closed = true; }
                else { field.append(c); }
            } else if (c == ',') {
                result.add(field.toString()); field.setLength(0); closed = false;
            } else if (c == '"' && field.length() == 0 && !closed) { quoted = true; }
            else if (closed || c == '"') { throw new IOException("Invalid CSV quoting."); }
            else { field.append(c); }
        }
        if (quoted) { throw new IOException("Unclosed CSV field."); }
        result.add(field.toString());
        return result.toArray(new String[0]);
    }
    private static Project getProjectRowInfo(String[] col) {
        Project project;
        String id = col[1];
        String name = col[2];
        boolean isPublished = Boolean.parseBoolean(col[3]);

        project = new Project(name, id);
        if (isPublished && !project.getIsPublished()) {
            project.updateIsPublished();
        }
        return project;
    }

    private static Canvas getCanvasRowInfo(String[] col) {
        int width = Integer.parseInt(col[1]);
        int height = Integer.parseInt(col[2]);
        String backgroundColor = col[3];
        return new Canvas(width, height, backgroundColor);
    }

    private static void getPaletteRowInfo(Project project, String[] col) {
        ColourPalette palette = project.getPalette();
        palette.setName(col[1]);
        String baseColour = col[2];
        String schemeType = col[3];

        List<String> colours = new ArrayList<>();
        if (!col[4].isEmpty()) {
            String[] colourArray = col[4].split(";");
            colours.addAll(Arrays.asList(colourArray));
        }

        if (!baseColour.isEmpty() && !schemeType.isEmpty()) {
            palette.generate(baseColour, schemeType, colours);
        } else {
            palette.setColours(colours);
        }
    }

    private static Drawing getDrawingRowInfo(String[] col, Project project) {
        Drawing currentDrawing;
        String layerId = col[1];
        String name = col[2];
        boolean visible = Boolean.parseBoolean(col[3]);
        int x = Integer.parseInt(col[4]);
        int y = Integer.parseInt(col[5]);
        double transparency = Double.parseDouble(col[6]);

        currentDrawing = new Drawing(layerId, name, x, y);
        if (!visible) {
            currentDrawing.toggleLayer();
        }
        currentDrawing.adjustTransparency(transparency);
        project.getCanvas().addLayer(currentDrawing);
        return currentDrawing;
    }

    private static Stroke getStrokeRowInfo(String[] col) {
        String colour = col[1];
        double width = Double.parseDouble(col[2]);
        Stroke stroke = new Stroke(colour, width);

        if (!col[3].isEmpty()) {
            String[] pointPairs = col[3].split(";");
            for (String pair : pointPairs) {
                String[] xy = pair.split(":");
                double x = Double.parseDouble(xy[0]);
                double y = Double.parseDouble(xy[1]);
                stroke.addPoint(x, y);
            }
        }
        return stroke;
    }

    private static Image getImageRowInfo(String[] col) throws IOException {
        String layerId = col[1];
        String name = col[2];
        boolean visible = Boolean.parseBoolean(col[3]);
        int x = Integer.parseInt(col[4]);
        int y = Integer.parseInt(col[5]);
        double transparency = Double.parseDouble(col[6]);
        String imagePath = col[7];

        BufferedImage bufferedImage = ImageIO.read(new File(imagePath));
        if (bufferedImage == null) {
            throw new IOException("Invalid image file: " + imagePath);
        }
        Image imageLayer = new Image(layerId, name, x, y, imagePath, bufferedImage);
        if (!visible) {
            imageLayer.toggleLayer();
        }
        imageLayer.adjustTransparency(transparency);
        return imageLayer;
    }

    @Override
    public Project getProject(String projectId) {
        return loadedProjects.get(projectId);
    }

    @Override
    public boolean containsProject(String projectId) {
        return loadedProjects.containsKey(projectId);
    }

    @Override
    public void saveProject(Project project) {
        loadedProjects.put(project.getId(), project);
        markDirty(project.getId());
    }

    @Override
    public void unloadProject(String projectId) {
        loadedProjects.remove(projectId);
        cleanProjectIds.remove(projectId);
        if (currentProject != null && currentProject.getId().equals(projectId)) { currentProject = null; }
    }
    @Override
    public void writeProject(Project project) throws IOException {
        Path root = indexPath.toAbsolutePath().getParent();
        Path snapshots = root.resolve("snapshots");
        Files.createDirectories(snapshots);

        Path directory = Files.createTempDirectory(
                snapshots, "save-"
        );

        try {
            Path projectFile = writer.write(project, directory);
            updateIndex(project, projectFile);
        } catch (IOException | RuntimeException failure) {
            try {
                deleteFailedSnapshot(directory);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    /** Removes only the new snapshot created by a failed save, preserving earlier saves. */
    private void deleteFailedSnapshot(Path directory) throws IOException {
        Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file,
                    java.nio.file.attribute.BasicFileAttributes attributes) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path current, IOException failure) throws IOException {
                if (failure != null) {
                    throw failure;
                }
                Files.delete(current);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void updateIndex(Project project, Path projectFile)
            throws IOException {
        Path root = indexPath.toAbsolutePath().getParent();
        Path index = indexPath;
        List<String> rows = new ArrayList<>();

        if (Files.exists(index)) {
            for (String line : Files.readAllLines(
                    index, StandardCharsets.UTF_8)) {

                if (line.isBlank()) {
                    continue;
                }

                String[] columns = parseRow(line);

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
                CsvFormat.escape(project.getId())
                        + ","
                        + CsvFormat.escape(project.getName())
                        + ","
                        + CsvFormat.escape(projectFile)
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
