package data_access;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import entity.QuestStatus;
import entity.UserQuest;
import use_case.accept_quest.AcceptQuestUserQuestDataAccessInterface;
import use_case.cancel_quest.CancelQuestUserQuestDataAccessInterface;
import use_case.complete_quest.CompleteQuestUserQuestDataAccessInterface;
import use_case.view_dashboard.ViewDashboardUserQuestDataAccessInterface;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Saves every user's quest progress (in progress, completed, cancelled, with
 * timestamps) to a CSV file, so it is still there after the app restarts.
 *
 * Reads the file once when created and keeps the rows in memory; every save
 * rewrites the whole file. That is plenty fast for one person's quests.
 *
 * File columns: username, questId, status, startedAt, completedAt, cancelledAt.
 * Times are ISO dates like 2026-11-29T11:30; a blank cell means "not yet".
 */
public class FileUserQuestDataAccessObject implements
        AcceptQuestUserQuestDataAccessInterface,
        CompleteQuestUserQuestDataAccessInterface,
        CancelQuestUserQuestDataAccessInterface,
        ViewDashboardUserQuestDataAccessInterface {

    private static final String[] HEADER =
            {"username", "questId", "status", "startedAt", "completedAt", "cancelledAt"};

    private final Path csvFile;
    // The rows from the file, kept in memory so reads don't touch the disk.
    private final InMemoryUserQuestDataAccessObject rows = new InMemoryUserQuestDataAccessObject();

    /**
     * Opens the progress file, creating it (and its folder) if it doesn't exist yet.
     *
     * @param csvFile where to keep the progress, e.g. ~/.linkedout/user-quests.csv
     */
    public FileUserQuestDataAccessObject(Path csvFile) {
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
            throw new UncheckedIOException("Could not open the quest progress file.", e);
        }
    }

    @Override
    public UserQuest getUserQuest(String username, String questId) {
        return rows.getUserQuest(username, questId);
    }

    @Override
    public void saveUserQuest(UserQuest userQuest) {
        rows.saveUserQuest(userQuest);
        try {
            writeAll();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save quest progress.", e);
        }
    }

    @Override
    public int countCompletedOn(String username, LocalDate day) {
        return rows.countCompletedOn(username, day);
    }

    @Override
    public List<UserQuest> getUserQuests(String username) {
        return rows.getUserQuests(username);
    }

    private void readAll() throws IOException {
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvFile.toFile())).withSkipLines(1).build()) {
            for (String[] row : reader.readAll()) {
                rows.saveUserQuest(new UserQuest(row[0], row[1], QuestStatus.valueOf(row[2]),
                        LocalDateTime.parse(row[3]), parseOrNull(row[4]), parseOrNull(row[5])));
            }
        } catch (CsvException e) {
            throw new IllegalStateException("The quest progress file is not valid CSV.", e);
        }
    }

    private void writeAll() throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(csvFile.toFile(), false))) {
            writer.writeNext(HEADER);
            for (UserQuest uq : rows.getAllUserQuests()) {
                writer.writeNext(new String[] {uq.getUsername(), uq.getQuestId(), uq.getStatus().name(),
                    uq.getStartedAt().toString(), textOrBlank(uq.getCompletedAt()), textOrBlank(uq.getCancelledAt())});
            }
        }
    }

    private static LocalDateTime parseOrNull(String text) {
        return text == null || text.isBlank() ? null : LocalDateTime.parse(text);
    }

    private static String textOrBlank(LocalDateTime time) {
        return time == null ? "" : time.toString();
    }
}
