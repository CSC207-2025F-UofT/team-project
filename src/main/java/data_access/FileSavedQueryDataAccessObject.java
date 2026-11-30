package data_access;

import entity.EphemerisData;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;



/**
 * Stores and retrieves saved observations using CSV files.
 */
public class FileSavedQueryDataAccessObject {
    private final Path directory;

    /**
     * Creates a FileSavedQueryDataAccessObject with the given directory.
     * @param directory The directory where saved observations are stored.
     */
    public FileSavedQueryDataAccessObject(Path directory) {
        this.directory = directory;
    }

    /**
     * Reads the saved observations belonging to a user.
     * @param username The username of the account.
     * @return The list of saved observations.
     * @throws IOException If the saved observations cannot be read.
     */
    public List<EphemerisData> read(String username) throws IOException {
        List<EphemerisData> results = new ArrayList<>();
        Path file = getFile(username);

        if (Files.notExists(file)) {
            return results;
        }

        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String[] row = line.split(",", -1);

            if (row.length != 6) {
                throw new IOException("Invalid saved observation.");
            }

            try {
                results.add(new EphemerisData(
                        row[0],
                        Integer.parseInt(row[1]),
                        Float.parseFloat(row[2]),
                        Float.parseFloat(row[3]),
                        Float.parseFloat(row[4]),
                        Float.parseFloat(row[5])));
            }
            catch (NumberFormatException ex) {
                throw new IOException("Invalid saved observation number.", ex);
            }
        }

        return results;
    }

    /**
     * Writes the user's saved observations to a CSV file.
     * @param username The username of the account.
     * @param results The list of observations to be saved.
     * @throws IOException If the observations cannot be written.
     */
    public void write(String username, List<EphemerisData> results)
            throws IOException {

        List<String> lines = new ArrayList<>();

        for (EphemerisData data : results) {
            String name = data.getName();

            if (name == null || name.contains(",")
                    || name.contains("\n") || name.contains("\r")) {
                throw new IOException("Unsupported observation name.");
            }

            List<Float> location = data.getObservationLocation();
            List<Float> position = data.getObservedObjectLocation();

            lines.add(name + ","
                    + data.getTime() + ","
                    + location.get(0) + ","
                    + location.get(1) + ","
                    + position.get(0) + ","
                    + position.get(1));
        }

        Files.createDirectories(directory);
        Files.write(getFile(username), lines, StandardCharsets.UTF_8);
    }

    /**
     * Gets the path of the CSV file associated with a username.
     * @param username The username of the account.
     * @return The path of the user's saved observations file.
     */
    private Path getFile(String username) {
        String id = UUID.nameUUIDFromBytes(
                username.getBytes(StandardCharsets.UTF_8)).toString();

        return directory.resolve(id + ".csv");
    }
}