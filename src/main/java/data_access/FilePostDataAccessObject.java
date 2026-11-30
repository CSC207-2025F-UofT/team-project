package data_access;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import entity.Post;
import use_case.upload.UploadDataAccessInterface;

/**
 * DAO for posts, implemented using a folder on disk.
 * Uploaded images are copied into the folder, and post details are stored in a CSV file inside it.
 */
public class FilePostDataAccessObject implements UploadDataAccessInterface {

    private static final String CSV_FILE_NAME = "posts.csv";
    private static final String HEADER = "title,username,celestialObject,dateTaken,imagePath";
    private static final int COLUMN_COUNT = 5;

    private final Path uploadFolder;
    private final Path csvFile;

    /**
     * Creates a FilePostDataAccessObject that stores posts in the given folder.
     * The folder is created on the first upload if it does not exist.
     * @param uploadFolder The folder for uploaded images and the posts CSV file.
     */
    public FilePostDataAccessObject(String uploadFolder) {
        this.uploadFolder = Paths.get(uploadFolder);
        this.csvFile = this.uploadFolder.resolve(CSV_FILE_NAME);
    }

    /**
     * Copies the post's image into the upload folder and adds the post to the CSV file.
     * @param post The post to save. Its image path points to the file the user selected.
     * @throws IOException If the image cannot be copied or the CSV file cannot be written.
     */
    @Override
    public void save(Post post) throws IOException {
        final Path source = Paths.get(post.getImagePath());
        Files.createDirectories(uploadFolder);

        // Prefix with the current time so two uploads with the same file name don't overwrite each other.
        final String storedName = System.currentTimeMillis() + "_" + source.getFileName();
        final Path destination = uploadFolder.resolve(storedName);
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);

        final boolean isNewFile = !Files.exists(csvFile);
        try (BufferedWriter writer = Files.newBufferedWriter(csvFile, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (isNewFile) {
                writer.write(HEADER);
                writer.newLine();
            }
            writer.write(toCsvRow(post.getTitle(), post.getUsername(), post.getCelestialObject(),
                    post.getDateTaken().toString(), destination.toString()));
            writer.newLine();
        }
    }

    /**
     * Gets all posts saved in the CSV file, in the order they were uploaded.
     * @return The saved posts, or an empty list if nothing has been uploaded yet.
     * @throws IOException If the CSV file cannot be read.
     */
    public List<Post> getAllPosts() throws IOException {
        final List<Post> posts = new ArrayList<>();
        if (!Files.exists(csvFile)) {
            return posts;
        }
        try (BufferedReader reader = Files.newBufferedReader(csvFile, StandardCharsets.UTF_8)) {
            // Skip the header.
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                final List<String> cols = parseCsvRow(line);
                if (cols.size() == COLUMN_COUNT) {
                    posts.add(new Post(cols.get(0), cols.get(1), cols.get(2),
                            LocalDate.parse(cols.get(3)), cols.get(4)));
                }
            }
        }
        return posts;
    }

    /**
     * Joins the values into one CSV row. Every value is quoted,
     * so titles containing commas or quotes are stored correctly.
     * @param values The values to join.
     * @return The CSV row.
     */
    private static String toCsvRow(String... values) {
        final StringBuilder row = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                row.append(',');
            }
            row.append('"').append(values[i].replace("\"", "\"\"")).append('"');
        }
        return row.toString();
    }

    /**
     * Splits one CSV row into its values, handling quoted values.
     * @param line The CSV row.
     * @return The values in the row.
     */
    private static List<String> parseCsvRow(String line) {
        final List<String> values = new ArrayList<>();
        final StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                }
                else if (c == '"') {
                    inQuotes = false;
                }
                else {
                    current.append(c);
                }
            }
            else if (c == '"') {
                inQuotes = true;
            }
            else if (c == ',') {
                values.add(current.toString());
                current.setLength(0);
            }
            else {
                current.append(c);
            }
        }
        values.add(current.toString());
        return values;
    }
}
