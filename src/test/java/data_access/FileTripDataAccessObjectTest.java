package data_access;

import entity.Trip;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileTripDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndReloadTrip() {

        Path file = tempDir.resolve("trips.json");

        FileTripDataAccessObject dao =
                new FileTripDataAccessObject(file);

        Trip trip = createTrip("trip-001", "user-001");

        dao.save(trip);

        // Simulate restarting the application.
        FileTripDataAccessObject reloadedDao =
                new FileTripDataAccessObject(file);

        Trip loadedTrip = reloadedDao.findById("trip-001");

        assertNotNull(loadedTrip);
        assertEquals("Tokyo", loadedTrip.getDestination());
        assertEquals("user-001", loadedTrip.getUserId());
        assertEquals(trip.getStartDate(), loadedTrip.getStartDate());
        assertEquals(trip.getEndDate(), loadedTrip.getEndDate());
    }

    @Test
    void testFindTripsByUser() {

        Path file = tempDir.resolve("trips.json");

        FileTripDataAccessObject dao =
                new FileTripDataAccessObject(file);

        dao.save(createTrip("trip-001", "user-001"));
        dao.save(createTrip("trip-002", "user-001"));
        dao.save(createTrip("trip-003", "user-002"));

        FileTripDataAccessObject reloadedDao =
                new FileTripDataAccessObject(file);

        List<Trip> userTrips =
                reloadedDao.findByUserId("user-001");

        assertEquals(2, userTrips.size());
    }

    @Test
    void testDeleteTripPersists() {

        Path file = tempDir.resolve("trips.json");

        FileTripDataAccessObject dao =
                new FileTripDataAccessObject(file);

        dao.save(createTrip("trip-001", "user-001"));
        dao.delete("trip-001");

        FileTripDataAccessObject reloadedDao =
                new FileTripDataAccessObject(file);

        assertNull(reloadedDao.findById("trip-001"));
    }

    @Test
    void testMissingFileStartsEmpty() {

        Path file = tempDir.resolve("missing.json");

        FileTripDataAccessObject dao =
                new FileTripDataAccessObject(file);

        assertTrue(dao.findByUserId("user-001").isEmpty());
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
