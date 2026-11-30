package data_access;

import entity.*;
import use_case.CommunityDataAccessInterface;

import javax.imageio.ImageIO;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * DAO for project data implemented using a File to convert the data.
 */
public class CommunitySaveDataAccess implements CommunityDataAccessInterface {
    private static final Path COMMUNITY_DIR = Paths.get("community_data", "published_projects");
    private static final Path PROJECTS_DIR = Paths.get("community_data", "projects");
    private static final Path IMAGES_DIR = Paths.get("community_data", "images");
    private static final Path COMMUNITY_CSV = COMMUNITY_DIR.resolve("communitydata.csv");

    @Override
    public void addToCommunity(Project project, String projectId, String name, String description, String userId, String displayName) {
        writeData(project, projectId, name, description, userId, displayName);
    }

    @Override
    public void modifyInCommunity(Project project, String projectId, String name, String description, String userId, String displayName) {
        if (!Files.exists(COMMUNITY_CSV)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(COMMUNITY_CSV);
            List<String> updatedLines = new ArrayList<>();
            boolean found = false;

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }

                String[] columns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                if (columns.length > 0 && columns[0].equals(projectId)) {
                    deleteOldProjectImages(projectId);
                    String projectFilePath = convertProjectToWriteable(project);

                    String likes = (columns.length > 4 && !columns[4].isBlank()) ? columns[4].trim() : "0";
                    String comments = (columns.length > 5) ? columns[5] : "";

                    String updatedRow = projectId + "," + escapeCsv(name) + ","
                            + escapeCsv(description) + "," + escapeCsv(projectFilePath)
                            + "," + escapeCsv(likes) + "," + escapeCsv(comments);
                    updatedLines.add(updatedRow);
                    found = true;
                } else {
                    updatedLines.add(line);
                }
            }

            if (found) {
                Files.write(COMMUNITY_CSV, updatedLines);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<CommunityPost> getAllCommunityPosts() {
        List<CommunityPost> posts = new ArrayList<>();
        if (!Files.exists(COMMUNITY_CSV)) {
            return posts;
        }

        try {
            List<String> lines = Files.readAllLines(COMMUNITY_CSV);
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }

                String[] columns = parseCsvLine(line);
                if (columns.length == 0) {
                    continue;
                }

                String projectId = columns[0];
                String title = columns.length > 1 ? columns[1] : "";
                String description = columns.length > 2 ? columns[2] : "";
                String projectFilePath = columns.length > 3 ? columns[3] : "";
                List<String> likes = columns.length > 4 ? splitSemicolonList(columns[4]) : new ArrayList<>();
                List<String> comments = columns.length > 5 ? splitSemicolonList(columns[5]) : new ArrayList<>();
                String authorUserId = columns.length > 6 ? columns[6] : "";
                String authorDisplayName = columns.length > 7 ? columns[7] : "";

                posts.add(new CommunityPost(
                        projectId,
                        title,
                        description,
                        projectFilePath,
                        likes,
                        comments,
                        authorUserId,
                        authorDisplayName
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return posts;
    }

    private List<String> splitSemicolonList(String raw) {
        List<String> items = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return items;
        }
        for (String item : raw.split(";")) {
            if (!item.isBlank()) {
                items.add(item);
            }
        }
        return items;
    }

    @Override
    public List<String> getLikesFromCommunity(String projectId) {
        List<String> likes = new ArrayList<>();
        if (projectId == null || !Files.exists(COMMUNITY_CSV)) {
            return likes;
        }

        try {
            List<String> lines = Files.readAllLines(COMMUNITY_CSV);
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] columns = parseCsvLine(line);
                if (columns.length > 4 && columns[0].equals(projectId)) {
                    String rawLikes = columns[4].trim();
                    if (!rawLikes.isEmpty()) {
                        for (String userId : rawLikes.split(";")) {
                            if (!userId.isBlank()) {
                                likes.add(userId.trim());
                            }
                        }
                    }
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return likes;
    }

    @Override
    public void updateLikes(String id, List<String> likes) {
        if (id == null || !Files.exists(COMMUNITY_CSV)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(COMMUNITY_CSV);
            List<String> updatedLines = new ArrayList<>();
            boolean found = false;

            String joinedLikes = "";
            if (likes != null && !likes.isEmpty()) {
                List<String> sanitizedLikes = new ArrayList<>();
                for (String likerId : likes) {
                    if (likerId != null && !likerId.isBlank()) {
                        sanitizedLikes.add(likerId.trim().replace(";", ""));
                    }
                }
                joinedLikes = String.join(";", sanitizedLikes);
            }

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }

                String[] rawColumns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                String[] parsedColumns = parseCsvLine(line);

                if (parsedColumns.length > 0 && parsedColumns[0].equals(id)) {
                    String projectId = rawColumns.length > 0 ? rawColumns[0] : escapeCsv(id);
                    String name = rawColumns.length > 1 ? rawColumns[1] : "";
                    String description = rawColumns.length > 2 ? rawColumns[2] : "";
                    String projectFilePath = rawColumns.length > 3 ? rawColumns[3] : "";
                    String updatedLikes = escapeCsv(joinedLikes);
                    String comments = rawColumns.length > 5 ? rawColumns[5] : "";
                    String authorUserId = rawColumns.length > 6 ? rawColumns[6] : "";
                    String displayName = rawColumns.length > 7 ? rawColumns[7] : "";

                    String updatedRow = projectId + "," + name + "," + description + ","
                            + projectFilePath + "," + updatedLikes + "," + comments + ","
                            + authorUserId + "," + displayName;
                    updatedLines.add(updatedRow);
                    found = true;
                } else {
                    updatedLines.add(line);
                }
            }

            if (found) {
                Files.write(COMMUNITY_CSV, updatedLines);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<String> getCommentsFromCommunity(String projectId) {
        List<String> comments = new ArrayList<>();
        if (projectId == null || !Files.exists(COMMUNITY_CSV)) {
            return comments;
        }

        try {
            List<String> lines = Files.readAllLines(COMMUNITY_CSV);
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] columns = parseCsvLine(line);
                if (columns.length > 5 && columns[0].equals(projectId)) {
                    String rawComments = columns[5];
                    if (!rawComments.isEmpty()) {
                        for (String comment : rawComments.split(";")) {
                            comments.add(comment);
                        }
                    }
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return comments;
    }

    @Override
    public void updateComments(String id, List<String> comments) {
        if (id == null || !Files.exists(COMMUNITY_CSV)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(COMMUNITY_CSV);
            List<String> updatedLines = new ArrayList<>();
            boolean found = false;

            String joinedComments = "";
            if (comments != null && !comments.isEmpty()) {
                List<String> sanitizedComments = new ArrayList<>();
                for (String comment : comments) {
                    if (comment != null) {
                        sanitizedComments.add(comment.replace(";", ","));
                    }
                }
                joinedComments = String.join(";", sanitizedComments);
            }

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }

                String[] rawColumns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                String[] parsedColumns = parseCsvLine(line);

                if (parsedColumns.length > 0 && parsedColumns[0].equals(id)) {
                    String projectId = rawColumns.length > 0 ? rawColumns[0] : escapeCsv(id);
                    String name = rawColumns.length > 1 ? rawColumns[1] : "";
                    String description = rawColumns.length > 2 ? rawColumns[2] : "";
                    String projectFilePath = rawColumns.length > 3 ? rawColumns[3] : "";
                    String likes = rawColumns.length > 4 ? rawColumns[4] : "0";
                    String updatedComments = escapeCsv(joinedComments);
                    String userId = rawColumns.length > 6 ? rawColumns[6] : "";
                    String displayName = rawColumns.length > 7 ? rawColumns[7] : "";

                    String updatedRow = projectId + "," + name + "," + description + ","
                            + projectFilePath + "," + likes + "," + updatedComments + ","
                            + userId + "," + displayName;
                    updatedLines.add(updatedRow);
                    found = true;
                } else {
                    updatedLines.add(line);
                }
            }

            if (found) {
                Files.write(COMMUNITY_CSV, updatedLines);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void deleteOldProjectImages(String projectId) {
        File imagesFolder = IMAGES_DIR.toFile();
        File[] files = imagesFolder.listFiles();

        if (files == null) {
            return;
        }

        String prefix = projectId + "_";
        for (File file : files) {
            String fileName = file.getName();
            if (fileName.startsWith(prefix) && fileName.endsWith(".png")) {
                file.delete();
            }
        }
    }

    private void writeData(Project project, String projectId, String name, String description, String userId, String displayName) {
        try {
            Files.createDirectories(COMMUNITY_DIR);

            String projectFilePath = convertProjectToWriteable(project);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(COMMUNITY_CSV.toFile(), true))) {
                writer.write(projectId + ","
                        + escapeCsv(name) + ","
                        + escapeCsv(description) + ","
                        + escapeCsv(projectFilePath) + ","
                        + "0" + "," + ","
                        + userId + ","
                        + escapeCsv(displayName));

                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String convertProjectToWriteable(Project project) {
        Path projectPath = PROJECTS_DIR.resolve(project.getId() + ".csv");

        try {
            Files.createDirectories(PROJECTS_DIR);
            Files.createDirectories(IMAGES_DIR);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(projectPath.toFile(), false))) {
                writeProjectRow(project, writer);

                Canvas canvas = project.getCanvas();
                writeCanvasRow(writer, canvas);

                ColourPalette palette = project.getPalette();
                writePaletteRow(palette, writer);

                writeLayerRow(project, canvas, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return projectPath.toString();
    }

    private void writeProjectRow(Project project, BufferedWriter writer) throws IOException {
        writer.write("PROJECT" + "," +
                project.getId() + ","
                + escapeCsv(project.getName()) + ","
                + project.getIsPublished());
        writer.newLine();
    }

    private static void writeCanvasRow(BufferedWriter writer, Canvas canvas) throws IOException {
        writer.write("CANVAS" + ","
                + canvas.getWidth() + ","
                + canvas.getHeight() + ","
                + canvas.getBackgroundColor());
        writer.newLine();
    }

    private void writePaletteRow(ColourPalette palette, BufferedWriter writer) throws IOException {
        String baseColour = palette.getBaseColour() != null ? palette.getBaseColour() : "";
        String schemeType = palette.getSchemeType() != null ? escapeCsv(palette.getSchemeType()) : "";
        String colours = String.join(";", palette.getColours());
        writer.write("PALETTE" + ","
                + escapeCsv(palette.getName())  + ","
                + baseColour + ","
                + schemeType + ","
                + colours);
        writer.newLine();
    }

    private void writeLayerRow(Project project, Canvas canvas, BufferedWriter writer) throws IOException {
        for (Layer layer : canvas.getLayers()) {
            if (layer instanceof Drawing) {
                Drawing drawing = (Drawing) layer;
                writer.write("DRAWING" + ","
                        + drawing.getLayerId() + ","
                        + escapeCsv(drawing.getName()) + ","
                        + drawing.isVisible() + ","
                        + drawing.getX() + ","
                        + drawing.getY() + ","
                        + drawing.getTransparency());
                writer.newLine();

                for (Stroke stroke : drawing.getStrokes()) {
                    List<String> pointStrings = new ArrayList<>();
                    for (Point2D.Double p : stroke.getPoints()) {
                        pointStrings.add(p.x + ":" + p.y);
                    }
                    String points = String.join(";", pointStrings);

                    writer.write("STROKE,"
                            + stroke.getColour() + ","
                            + stroke.getWidth() + ","
                            + points);
                    writer.newLine();
                }
            } else if (layer instanceof Image) {
                Image image = (Image) layer;
                Path imagePath = IMAGES_DIR.resolve(
                        project.getId() + "_" + image.getX() + "_" + image.getY() + ".png"
                );
                ImageIO.write(image.getEditedImage(), "png", imagePath.toFile());

                writer.write("IMAGE" + ","
                        + image.getLayerId() + ","
                        + escapeCsv(image.getName()) + ","
                        + image.isVisible() + ","
                        + image.getX() + ","
                        + image.getY() + ","
                        + image.getTransparency() + ","
                        + escapeCsv(imagePath.toString()
                ));
                writer.newLine();
            }
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\r\n", " ").replace("\n", " ");
        if (sanitized.contains(",") || sanitized.contains("\"")) {
            sanitized = "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }
        return sanitized;
    }

    private String[] parseCsvLine(String line) {
        String[] rawColumns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        for (int i = 0; i < rawColumns.length; i++) {
            String field = rawColumns[i];
            if (field.length() >= 2 && field.startsWith("\"") && field.endsWith("\"")) {
                field = field.substring(1, field.length() - 1).replace("\"\"", "\"");
            }
            rawColumns[i] = field;
        }
        return rawColumns;
    }
}
