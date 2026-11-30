package data_access;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import use_case.star_quest.StarQuestDataAccessInterface;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Saves which quests each user has starred to a CSV file (columns: username,
 * questId), so stars survive restarting the app.
 */
public class FileStarredQuestDataAccessObject implements StarQuestDataAccessInterface {

    private static final String[] HEADER = {"username", "questId"};

    private final Path csvFile;
    // "username::questId" for every star, kept in memory so reads don't touch the disk.
    private final Set<String> stars = new LinkedHashSet<>();

    /**
     * Opens the stars file, creating it (and its folder) if it doesn't exist yet.
     *
     * @param csvFile where to keep the stars, e.g. ~/.linkedout/starred-quests.csv
     */
    public FileStarredQuestDataAccessObject(Path csvFile) {
        this.csvFile = csvFile;
        try {
            if (csvFile.getParent() != null) {
                Files.createDirectories(csvFile.getParent());
            }
            if (Files.notExists(csvFile)) {
                writeAll();
            } else {
                readAll();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not open the starred quests file.", e);
        }
    }

    @Override
    public void setStarred(String username, String questId, boolean starred) {
        boolean changed = starred ? stars.add(key(username, questId)) : stars.remove(key(username, questId));
        if (!changed) {
            return;
        }
        try {
            writeAll();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save starred quests.", e);
        }
    }

    /**
     * Whether a user has starred a quest.
     *
     * @param username the user
     * @param questId  the quest
     * @return true if starred
     */
    public boolean isStarred(String username, String questId) {
        return stars.contains(key(username, questId));
    }

    private static String key(String username, String questId) {
        return username + "::" + questId;
    }

    private void readAll() throws IOException {
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvFile.toFile())).withSkipLines(1).build()) {
            for (String[] row : reader.readAll()) {
                stars.add(key(row[0], row[1]));
            }
        } catch (CsvException e) {
            throw new IllegalStateException("The starred quests file is not valid CSV.", e);
        }
    }

    private void writeAll() throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(csvFile.toFile(), false))) {
            writer.writeNext(HEADER);
            for (String star : stars) {
                writer.writeNext(star.split("::", 2));
            }
        }
    }
}
