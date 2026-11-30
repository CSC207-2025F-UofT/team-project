package data_access;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStarredQuestDataAccessObjectTest {

    @TempDir
    Path folder;

    @Test
    void starsSurviveRestartAndArePerUser() {
        Path file = folder.resolve("nested").resolve("starred-quests.csv");
        FileStarredQuestDataAccessObject before = new FileStarredQuestDataAccessObject(file);
        before.setStarred("daniel", "1", true);
        before.setStarred("daniel", "2", true);
        before.setStarred("daniel", "2", false);

        FileStarredQuestDataAccessObject after = new FileStarredQuestDataAccessObject(file);
        assertTrue(after.isStarred("daniel", "1"));
        assertFalse(after.isStarred("daniel", "2"));
        assertFalse(after.isStarred("lucy", "1"));
    }

    @Test
    void starringTwiceDoesNotRewriteTheFile() throws IOException {
        Path file = folder.resolve("starred-quests.csv");
        FileStarredQuestDataAccessObject dao = new FileStarredQuestDataAccessObject(file);
        dao.setStarred("daniel", "1", true);
        Files.delete(file);   // if the second identical star tried to save, the file would come back

        dao.setStarred("daniel", "1", true);
        assertFalse(Files.exists(file));
        assertTrue(dao.isStarred("daniel", "1"));
    }

    @Test
    void unreadableLocationFails() throws IOException {
        Path blocker = folder.resolve("not-a-folder");
        Files.writeString(blocker, "a file, so it can't hold starred-quests.csv");

        assertThrows(UncheckedIOException.class,
                () -> new FileStarredQuestDataAccessObject(blocker.resolve("starred-quests.csv")));
    }

    @Test
    void failedSaveLeavesLastGoodSaveIntact() throws IOException {
        Path file = folder.resolve("starred-quests.csv");
        FileStarredQuestDataAccessObject dao = new FileStarredQuestDataAccessObject(file);
        dao.setStarred("daniel", "1", true);
        String lastGoodSave = Files.readString(file);
        // Block the temporary file, so the next save fails partway, like a crash mid-save.
        Files.createDirectory(folder.resolve("starred-quests.csv.tmp"));

        assertThrows(UncheckedIOException.class, () -> dao.setStarred("daniel", "2", true));
        assertEquals(lastGoodSave, Files.readString(file));
        assertTrue(new FileStarredQuestDataAccessObject(file).isStarred("daniel", "1"));
    }

    @Test
    void saveLeavesNoTemporaryFileBehind() throws IOException {
        Path file = folder.resolve("starred-quests.csv");
        FileStarredQuestDataAccessObject dao = new FileStarredQuestDataAccessObject(file);
        dao.setStarred("daniel", "1", true);
        assertFalse(Files.exists(folder.resolve("starred-quests.csv.tmp")));
    }
}
