package entity;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class FocusSessionTest {
    @Test
    void testCreateSession() {
        FocusSession session = new FocusSession(1500);

        assertNotNull(session.getId());
        assertEquals(1500, session.getDurationSeconds());
        assertNotNull(session.getCompletedAt());
    }

    @Test
    void testUniqueSessionId() {
        FocusSession session1 = new FocusSession(60);
        FocusSession session2 = new FocusSession(60);

        assertNotEquals(session1.getId(), session2.getId());
    }

    @Test
    void testConstructorWithExistingData() {
        LocalDateTime time =
                LocalDateTime.of(2026, 12, 1, 12, 0);

        FocusSession session =
                new FocusSession("session1", 600, time);

        assertEquals("session1", session.getId());
        assertEquals(600, session.getDurationSeconds());
        assertEquals(time, session.getCompletedAt());
    }
}
