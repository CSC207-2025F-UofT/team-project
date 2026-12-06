package entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class ActivityTest {

    @Test
    void testValidActivity() {
        Activity activity = new Activity(
                "activity-001",
                "trip-001",
                "Visit Sensoji Temple",
                LocalDate.of(2027, 1, 10),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                "Asakusa",
                "Visit the temple"
        );

        assertEquals("activity-001", activity.getActivityId());
        assertEquals("trip-001", activity.getTripId());
        assertEquals("Visit Sensoji Temple", activity.getName());
        assertEquals(LocalDate.of(2027, 1, 10),
                activity.getDate());
        assertEquals(LocalTime.of(9, 0),
                activity.getStartTime());
        assertEquals(LocalTime.of(11, 0),
                activity.getEndTime());
        assertEquals("Asakusa", activity.getLocation());
        assertEquals("Visit the temple",
                activity.getDescription());
    }

    @Test
    void testEmptyNameRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Activity(
                        "activity-001", "trip-001", " ",
                        LocalDate.of(2027, 1, 10),
                        LocalTime.of(9, 0),
                        LocalTime.of(11, 0),
                        "Tokyo", ""
                ));
    }

    @Test
    void testInvalidTimeRangeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Activity(
                        "activity-001", "trip-001", "Lunch",
                        LocalDate.of(2027, 1, 10),
                        LocalTime.of(14, 0),
                        LocalTime.of(12, 0),
                        "Tokyo", ""
                ));
    }

    @Test
    void testEqualStartAndEndRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Activity(
                        "activity-001", "trip-001", "Lunch",
                        LocalDate.of(2027, 1, 10),
                        LocalTime.of(12, 0),
                        LocalTime.of(12, 0),
                        "Tokyo", ""
                ));
    }

    @Test
    void testBlankTripIdRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Activity(
                        "activity-001", "", "Lunch",
                        LocalDate.of(2027, 1, 10),
                        LocalTime.of(12, 0),
                        LocalTime.of(13, 0),
                        "Tokyo", ""
                ));
    }

    @Test
    void testNameIsTrimmed() {
        Activity activity = new Activity(
                "activity-001",
                "trip-001",
                "  Shopping  ",
                LocalDate.of(2027, 1, 10),
                LocalTime.of(15, 0),
                LocalTime.of(17, 0),
                null,
                null
        );

        assertEquals("Shopping", activity.getName());
        assertEquals("", activity.getLocation());
        assertEquals("", activity.getDescription());
    }
}
