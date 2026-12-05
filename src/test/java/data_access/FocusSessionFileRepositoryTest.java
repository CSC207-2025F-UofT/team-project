package data_access;
import entity.FocusSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FocusSessionFileRepositoryTest {
    @TempDir
    Path directory;

    private Path filePath;
    private FocusSessionFileRepository repository;

    @BeforeEach
    void setUp() {
        filePath = directory.resolve("sessions.txt");
        repository = new FocusSessionFileRepository(filePath);
    }

    @Test
    void testLoadWhenFileDoesNotExist() {
        assertTrue(repository.loadSessions().isEmpty());
    }

    @Test
    void testSaveAndLoadSession() {
        FocusSession session = new FocusSession(1500);

        repository.saveSessions(List.of(session));

        List<FocusSession> loaded =
                repository.loadSessions();

        assertEquals(1, loaded.size());
        assertEquals(session.getId(),
                loaded.get(0).getId());
        assertEquals(session.getDurationSeconds(),
                loaded.get(0).getDurationSeconds());
        assertEquals(session.getCompletedAt(),
                loaded.get(0).getCompletedAt());
    }

    @Test
    void testSaveMultipleSessions() {
        FocusSession session1 = new FocusSession(600);
        FocusSession session2 = new FocusSession(1500);

        repository.saveSessions(List.of(session1, session2));

        List<FocusSession> loaded =
                repository.loadSessions();

        assertEquals(2, loaded.size());
        assertEquals(session1.getId(),
                loaded.get(0).getId());
        assertEquals(session2.getId(),
                loaded.get(1).getId());
    }

    @Test
    void testSaveEmptyList() {
        repository.saveSessions(List.of());

        assertTrue(repository.loadSessions().isEmpty());
    }

    @Test
    void testOverwriteExistingFile() {
        FocusSession session1 = new FocusSession(600);
        FocusSession session2 = new FocusSession(1500);

        repository.saveSessions(List.of(session1));
        repository.saveSessions(List.of(session2));

        List<FocusSession> loaded =
                repository.loadSessions();

        assertEquals(1, loaded.size());
        assertEquals(session2.getId(),
                loaded.get(0).getId());
    }

    @Test
    void testLoadAfterRestart() {
        LocalDateTime time =
                LocalDateTime.of(2026, 12, 1, 12, 0);

        FocusSession session =
                new FocusSession("session1", 600, time);

        repository.saveSessions(List.of(session));

        FocusSessionFileRepository newRepository =
                new FocusSessionFileRepository(filePath);

        List<FocusSession> loaded =
                newRepository.loadSessions();

        assertEquals(1, loaded.size());
        assertEquals("session1", loaded.get(0).getId());
        assertEquals(600, loaded.get(0).getDurationSeconds());
        assertEquals(time, loaded.get(0).getCompletedAt());
    }

    @Test
    void testInvalidSessionRecord() throws Exception {
        Files.writeString(filePath, "invalid record");

        assertThrows(IllegalStateException.class,
                () -> repository.loadSessions());
    }

    @Test
    void testInvalidDurationRecord() throws Exception {
        Files.writeString(filePath,
                "session1,abc,2026-12-01T12:00");

        assertThrows(IllegalStateException.class,
                () -> repository.loadSessions());
    }

    @Test
    void testInvalidDateRecord() throws Exception {
        Files.writeString(filePath,
                "session1,600,invalid-date");

        assertThrows(IllegalStateException.class,
                () -> repository.loadSessions());
    }

    @Test
    void testSaveFailure() throws Exception {
        Path invalidParent = directory.resolve("file");
        Files.createFile(invalidParent);

        FocusSessionFileRepository invalidRepository =
                new FocusSessionFileRepository(
                        invalidParent.resolve("sessions.txt"));

        assertThrows(IllegalStateException.class,
                () -> invalidRepository.saveSessions(
                        List.of(new FocusSession(60))));
    }
}
