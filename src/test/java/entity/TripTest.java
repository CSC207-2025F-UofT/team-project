package entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class TripTest {

    @Test
    void testCreateValidTrip() {
        LocalDate start = LocalDate.of(2027, 1, 10);
        LocalDate end = LocalDate.of(2027, 1, 15);

        Trip trip = new Trip(
                "trip-001",
                "user-001",
                "Tokyo",
                start,
                end
        );

        assertEquals("trip-001", trip.getTripId());
        assertEquals("user-001", trip.getUserId());
        assertEquals("Tokyo", trip.getDestination());
        assertEquals(start, trip.getStartDate());
        assertEquals(end, trip.getEndDate());
    }

    @Test
    void testInvalidDateRange() {
        assertThrows(IllegalArgumentException.class, () ->
                new Trip(
                        "trip-002",
                        "user-001",
                        "Paris",
                        LocalDate.of(2027, 2, 20),
                        LocalDate.of(2027, 2, 10)
                )
        );
    }

    @Test
    void testEmptyDestination() {
        assertThrows(IllegalArgumentException.class, () ->
                new Trip(
                        "trip-003",
                        "user-001",
                        "   ",
                        LocalDate.of(2027, 3, 1),
                        LocalDate.of(2027, 3, 5)
                )
        );
    }

    @Test
    void testSameDayTrip() {
        LocalDate date = LocalDate.of(2027, 4, 5);

        Trip trip = new Trip(
                "trip-004", "user-001", "Ottawa", date, date
        );

        assertEquals(date, trip.getEndDate());
    }

    @Test
    void isWithinTripDatesIncludesFirstAndLastDay() {
        Trip trip = new Trip("trip-001", "user-001", "Tokyo",
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 15));

        assertTrue(trip.isWithinTripDates(LocalDate.of(2027, 1, 10)));
        assertTrue(trip.isWithinTripDates(LocalDate.of(2027, 1, 12)));
        assertTrue(trip.isWithinTripDates(LocalDate.of(2027, 1, 15)));
        assertFalse(trip.isWithinTripDates(LocalDate.of(2027, 1, 9)));
        assertFalse(trip.isWithinTripDates(LocalDate.of(2027, 1, 16)));
        assertFalse(trip.isWithinTripDates(null));
    }

    @Test
    void dateDuringTripKeepsDatesInsideTheTrip() {
        Trip trip = new Trip("trip-001", "user-001", "Tokyo",
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 15));

        assertEquals(LocalDate.of(2027, 1, 12),
                trip.dateDuringTrip(LocalDate.of(2027, 1, 12)));
        assertEquals(LocalDate.of(2027, 1, 10),
                trip.dateDuringTrip(LocalDate.of(2026, 12, 1)));
        assertEquals(LocalDate.of(2027, 1, 10),
                trip.dateDuringTrip(LocalDate.of(2027, 2, 1)));
    }
}
