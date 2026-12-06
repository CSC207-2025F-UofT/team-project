package data_access;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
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
import use_case.explore.ExploreDataAccessInterface;
import use_case.upload.UploadDataAccessInterface;

/**
 * DAO for posts, implemented using a folder on disk and an optional set of mock posts.
 * Uploaded images are copied into the upload folder, and post details are stored in a CSV file inside it.
 * Mock posts are read from a CSV file in the resources, and their images are also in the resources.
 */
public class FilePostDataAccessObject implements UploadDataAccessInterface, ExploreDataAccessInterface {

    private static final String CSV_FILE_NAME = "posts.csv";
    private static final String HEADER = "title,username,celestialObject,dateTaken,imagePath";
    private static final int COLUMN_COUNT = 5;

    private final Path uploadFolder;
    private final Path csvFile;
    private final String mockPostsResource;

    /**
     * Creates a FilePostDataAccessObject that stores posts in the given folder, without mock posts.
     * The folder is created on the first upload if it does not exist.
     * @param uploadFolder The folder for uploaded images and the posts CSV file.
     */
    public FilePostDataAccessObject(String uploadFolder) {
        this(uploadFolder, null);
    }

    /**
     * Creates a FilePostDataAccessObject that stores posts in the given folder and also reads mock posts.
     * The folder is created on the first upload if it does not exist.
     * @param uploadFolder The folder for uploaded images and the posts CSV file.
     * @param mockPostsResource The resource path of the mock posts CSV file, e.g. "/explore/mock_posts.csv".
     *                          Each image file name in it is looked up in the "images" folder next to it.
     */
    public FilePostDataAccessObject(String uploadFolder, String mockPostsResource) {
        this.uploadFolder = Paths.get(uploadFolder);
        this.csvFile = this.uploadFolder.resolve(CSV_FILE_NAME);
        this.mockPostsResource = mockPostsResource;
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
     * Gets all mock posts and all uploaded posts.
     * The image path of a mock post is a resource path starting with "/",
     * and the image path of an uploaded post is a file path.
     * @return The mock posts followed by the uploaded posts, or an empty list if there are none.
     * @throws IOException If a CSV file cannot be read.
     */
    @Override
    public List<Post> getAllPosts() throws IOException {
        final List<Post> posts = new ArrayList<>(readMockPosts());
        if (Files.exists(csvFile)) {
            try (BufferedReader reader = Files.newBufferedReader(csvFile, StandardCharsets.UTF_8)) {
                posts.addAll(readPosts(reader, ""));
            }
        }
        return posts;
    }

    /**
     * Reads the mock posts from the resources.
     * @return The mock posts, or an empty list if there is no mock posts file.
     * @throws IOException If the mock posts file cannot be read.
     */
    private List<Post> readMockPosts() throws IOException {
        if (mockPostsResource == null) {
            return new ArrayList<>();
        }
        final InputStream stream = getClass().getResourceAsStream(mockPostsResource);
        if (stream == null) {
            return new ArrayList<>();
        }
        // Mock image file names are relative to the "images" folder next to the CSV file.
        final String imageFolder = mockPostsResource.substring(0, mockPostsResource.lastIndexOf('/') + 1)
                + "images/";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return readPosts(reader, imageFolder);
        }
    }

    /**
     * Reads posts from a CSV file whose first line is a header.
     * @param reader The reader for the CSV file.
     * @param imagePrefix The text to put in front of each image path.
     * @return The posts in the file. Rows with the wrong number of values are skipped.
     * @throws IOException If the file cannot be read.
     */
    private static List<Post> readPosts(BufferedReader reader, String imagePrefix) throws IOException {
        final List<Post> posts = new ArrayList<>();
        // Skip the header.
        reader.readLine();
        String line;
        while ((line = reader.readLine()) != null) {
            final List<String> cols = parseCsvRow(line);
            if (cols.size() == COLUMN_COUNT) {
                posts.add(new Post(cols.get(0), cols.get(1), cols.get(2),
                        LocalDate.parse(cols.get(3).trim()), imagePrefix + cols.get(4).trim()));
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
