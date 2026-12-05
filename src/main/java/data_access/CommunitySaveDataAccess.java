package data_access;

import entity.*;
import use_case.browse_community.BrowseCommunityDataAccessInterface;
import use_case.publish_project.PublishProjectDataAccessInterface;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for project data implemented using a File to convert the data. (read & write)
 *   0: projectId, 1: name, 2: description, 3: imagePath
 *   4: likes (seperated by semi column, holds userIds), 5: comments (semicolon-separated)
 *   6: authorUserId, 7: authorDisplayName
 */
public class CommunitySaveDataAccess
        implements PublishProjectDataAccessInterface, BrowseCommunityDataAccessInterface {
    private static final Path COMMUNITY_DIR = Paths.get("community_data", "published_projects");
    private static final Path IMAGES_DIR = Paths.get("community_data", "images");
    private static final Path COMMUNITY_CSV = COMMUNITY_DIR.resolve("communitydata.csv");
    private final ProjectImageRenderer imageRenderer = new ProjectImageRenderer();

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
                    String projectFilePath = saveProjectAsPng(project);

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
    public List<CommunityPost> getPosts() {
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

                String[] col = parseCsvLine(line);
                if (col.length == 0) {
                    continue;
                }

                String projectId = col[0];
                String title = col.length > 1 ? col[1] : "";
                String description = col.length > 2 ? col[2] : "";
                String projectFilePath = col.length > 3 ? col[3] : "";
                List<String> likes = col.length > 4 ? getListFromString(col[4]) : new ArrayList<>();
                List<String> comments = col.length > 5 ? getListFromString(col[5]) : new ArrayList<>();
                String authorUserId = col.length > 6 ? col[6] : "";
                String authorDisplayName = col.length > 7 ? col[7] : "";

                posts.add(new CommunityPost(
                        projectId, title, description, projectFilePath,
                        likes, comments, authorUserId, authorDisplayName
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return posts;
    }

    private List<String> getListFromString(String raw) {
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
    public List<String> getLikes(String projectId) {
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
                String[] col = parseCsvLine(line);
                if (col.length > 4 && col[0].equals(projectId)) {
                    String stringLike = col[4].trim();
                    if (!stringLike.isEmpty()) {
                        for (String userId : stringLike.split(";")) {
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
                List<String> likesToBeAdded = new ArrayList<>();
                for (String likerId : likes) {
                    if (likerId != null && !likerId.isBlank()) {
                        likesToBeAdded.add(likerId.trim().replace(";", ""));
                    }
                }
                joinedLikes = String.join(";", likesToBeAdded);
            }

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }

                String[] col = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                String[] parsedColumns = parseCsvLine(line);

                if (parsedColumns.length > 0 && parsedColumns[0].equals(id)) {
                    String projectId = col.length > 0 ? col[0] : escapeCsv(id);
                    String name = col.length > 1 ? col[1] : "";
                    String description = col.length > 2 ? col[2] : "";
                    String projectFilePath = col.length > 3 ? col[3] : "";
                    String updatedLikes = escapeCsv(joinedLikes);
                    String comments = col.length > 5 ? col[5] : "";
                    String authorUserId = col.length > 6 ? col[6] : "";
                    String displayName = col.length > 7 ? col[7] : "";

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
    public List<String> getComments(String projectId) {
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
                String[] col = parseCsvLine(line);
                if (col.length > 5 && col[0].equals(projectId)) {
                    String rawComments = col[5];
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
                List<String> commentsToBeAdded = new ArrayList<>();
                for (String comment : comments) {
                    if (comment != null) {
                        commentsToBeAdded.add(comment.replace(";", ","));
                    }
                }
                joinedComments = String.join(";", commentsToBeAdded);
            }

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }

                String[] col = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                String[] parsedColumns = parseCsvLine(line);

                if (parsedColumns.length > 0 && parsedColumns[0].equals(id)) {
                    String projectId = col.length > 0 ? col[0] : escapeCsv(id);
                    String name = col.length > 1 ? col[1] : "";
                    String description = col.length > 2 ? col[2] : "";
                    String projectFilePath = col.length > 3 ? col[3] : "";
                    String likes = col.length > 4 ? col[4] : "0";
                    String updatedComments = escapeCsv(joinedComments);
                    String userId = col.length > 6 ? col[6] : "";
                    String displayName = col.length > 7 ? col[7] : "";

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

            String projectFilePath = saveProjectAsPng(project);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(COMMUNITY_CSV.toFile(), true))) {
                writer.write(projectId + ","
                        + escapeCsv(name) + ","
                        + escapeCsv(description) + ","
                        + escapeCsv(projectFilePath) + ","
                        + "," + "," //likes and comment are empty
                        + userId + ","
                        + escapeCsv(displayName));

                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String saveProjectAsPng(Project project) {
        Path imagePath = IMAGES_DIR.resolve(project.getId() + ".png");

        try {
            Files.createDirectories(IMAGES_DIR);
            BufferedImage outputImage = imageRenderer.render(project);
            ImageIO.write(outputImage, "png", imagePath.toFile());
        } catch (IOException e) {
            e.printStackTrace();
        }

        return imagePath.toString();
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
