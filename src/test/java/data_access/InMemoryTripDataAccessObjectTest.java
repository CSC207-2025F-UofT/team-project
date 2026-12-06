package data_access;

import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTripDataAccessObjectTest {

    @Test
    void testSaveAndFindById() {
        InMemoryTripDataAccessObject dao =
                new InMemoryTripDataAccessObject();

        Trip trip = createTrip("trip-001", "user-001");

        dao.save(trip);

        assertSame(trip, dao.findById("trip-001"));
    }

    @Test
    void testFindByUserId() {
        InMemoryTripDataAccessObject dao =
                new InMemoryTripDataAccessObject();

        dao.save(createTrip("trip-001", "user-001"));
        dao.save(createTrip("trip-002", "user-001"));
        dao.save(createTrip("trip-003", "user-002"));

        List<Trip> trips = dao.findByUserId("user-001");

        assertEquals(2, trips.size());
    }

    @Test
    void testDeleteTrip() {
        InMemoryTripDataAccessObject dao =
                new InMemoryTripDataAccessObject();

        dao.save(createTrip("trip-001", "user-001"));

        dao.delete("trip-001");

        assertNull(dao.findById("trip-001"));
    }

    @Test
    void testFindMissingTrip() {
        InMemoryTripDataAccessObject dao =
                new InMemoryTripDataAccessObject();

        assertNull(dao.findById("missing-id"));
    }

    private Trip createTrip(String tripId, String userId) {
        return new Trip(
                tripId,
                userId,
                "Tokyo",
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 15)
        );
    }
}
