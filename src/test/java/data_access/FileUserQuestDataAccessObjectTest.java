package data_access;

import entity.QuestStatus;
import entity.UserQuest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileUserQuestDataAccessObjectTest {

    private static final LocalDateTime T = LocalDateTime.of(2026, 11, 29, 11, 30);

    /** JUnit gives each test a fresh empty folder, so tests never touch real progress. */
    @TempDir
    Path folder;

    @Test
    void createsFileWithHeaderInNewFolder() throws IOException {
        Path file = folder.resolve("nested").resolve("user-quests.csv");
        new FileUserQuestDataAccessObject(file);

        assertTrue(Files.exists(file));
        assertTrue(Files.readAllLines(file).get(0).contains("username"));
    }

    @Test
    void progressSurvivesRestart() {
        Path file = folder.resolve("user-quests.csv");
        FileUserQuestDataAccessObject before = new FileUserQuestDataAccessObject(file);

        UserQuest done = new UserQuest("daniel", "1", T);
        done.complete(T.plusMinutes(30));
        UserQuest gaveUp = new UserQuest("daniel", "2", T);
        gaveUp.cancel(T.plusMinutes(5));
        before.saveUserQuest(done);
        before.saveUserQuest(gaveUp);
        before.saveUserQuest(new UserQuest("daniel", "3", T));
        before.saveUserQuest(new UserQuest("lucy", "1", T));

        FileUserQuestDataAccessObject after = new FileUserQuestDataAccessObject(file);

        UserQuest loaded = after.getUserQuest("daniel", "1");
        assertEquals(QuestStatus.COMPLETED, loaded.getStatus());
        assertEquals(T, loaded.getStartedAt());
        assertEquals(T.plusMinutes(30), loaded.getCompletedAt());
        assertNull(loaded.getCancelledAt());
        assertEquals(T.plusMinutes(5), after.getUserQuest("daniel", "2").getCancelledAt());
        assertTrue(after.getUserQuest("daniel", "3").isInProgress());
        assertEquals(3, after.getUserQuests("daniel").size());
        assertEquals(1, after.countCompletedOn("daniel", LocalDate.of(2026, 11, 29)));
    }

    @Test
    void savingAgainReplacesTheOldRecord() {
        Path file = folder.resolve("user-quests.csv");
        FileUserQuestDataAccessObject dao = new FileUserQuestDataAccessObject(file);
        UserQuest quest = new UserQuest("daniel", "1", T);
        dao.saveUserQuest(quest);
        quest.complete(T.plusMinutes(20));
        dao.saveUserQuest(quest);

        List<UserQuest> reloaded = new FileUserQuestDataAccessObject(file).getUserQuests("daniel");
        assertEquals(1, reloaded.size());
        assertEquals(QuestStatus.COMPLETED, reloaded.get(0).getStatus());
    }

    @Test
    void unreadableLocationFails() throws IOException {
        Path blocker = folder.resolve("not-a-folder");
        Files.writeString(blocker, "this is a file, so it can't hold user-quests.csv");

        assertThrows(UncheckedIOException.class,
                () -> new FileUserQuestDataAccessObject(blocker.resolve("user-quests.csv")));
    }

    @Test
    void failedSaveLeavesLastGoodSaveIntact() throws IOException {
        Path file = folder.resolve("user-quests.csv");
        FileUserQuestDataAccessObject dao = new FileUserQuestDataAccessObject(file);
        dao.saveUserQuest(new UserQuest("daniel", "1", T));
        String lastGoodSave = Files.readString(file);
        // Block the temporary file, so the next save fails partway, like a crash mid-save.
        Files.createDirectory(folder.resolve("user-quests.csv.tmp"));

        assertThrows(UncheckedIOException.class, () -> dao.saveUserQuest(new UserQuest("daniel", "2", T)));
        assertEquals(lastGoodSave, Files.readString(file));
        assertNotNull(new FileUserQuestDataAccessObject(file).getUserQuest("daniel", "1"));
    }

    @Test
    void saveLeavesNoTemporaryFileBehind() throws IOException {
        Path file = folder.resolve("user-quests.csv");
        FileUserQuestDataAccessObject dao = new FileUserQuestDataAccessObject(file);
        dao.saveUserQuest(new UserQuest("daniel", "1", T));
        assertFalse(Files.exists(folder.resolve("user-quests.csv.tmp")));
    }

    @Test
    void brokenCsvFails() throws IOException {
        Path file = folder.resolve("user-quests.csv");
        Files.writeString(file, "username,questId,status,startedAt,completedAt,cancelledAt\n\"broken");

        assertThrows(UncheckedIOException.class, () -> new FileUserQuestDataAccessObject(file));
    }

    @Test
    void unknownStatusFails() throws IOException {
        Path file = folder.resolve("user-quests.csv");
        Files.writeString(file, "username,questId,status,startedAt,completedAt,cancelledAt\n"
                + "daniel,1,FINISHED,2026-11-29T11:30,,\n");

        assertThrows(IllegalArgumentException.class, () -> new FileUserQuestDataAccessObject(file));
    }
}
