package data_access;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import entity.ImageType;
import entity.Location;
import entity.Photo;
import entity.Trip;
import use_case.TripAccessException;

import static org.junit.jupiter.api.Assertions.*;

class SqliteDataAccessObjectTest extends DataAccessContractTest<SqliteDataAccessObject> {

    @Override
    protected SqliteDataAccessObject createDao(Path dir) {
        return new SqliteDataAccessObject(dir.resolve("test.db").toString());
    }

    @Test
    void dataSurvivesNewDaoInstance() {
        Photo photo = new Photo("p1", ImageType.JPEG, new Location(45.5, -73.6, MONTREAL), T0);
        Trip trip = new Trip("t1", "Trip", T0, T0, List.of("p1"));
        dao.writePhoto(photo);
        dao.writeTrip(trip);

        SqliteDataAccessObject reopened = createDao(tempDir);   // same file, brand-new object

        assertTripEquals(trip, reopened.getTripById("t1"));
        assertPhotoEquals(photo, reopened.getPhotoById("p1"));
        assertEquals(List.of("p1"), idsOf(reopened.getPhotosByTripId("t1")));
    }

    @Test
    void tripReferencingMissingPhotoIsRejected() {
        assertThrows(TripAccessException.class,
            () -> dao.writeTrip(new Trip("t1", "Trip", T0, T0, List.of("ghost"))));
        assertNull(dao.getTripById("t1"));
    }

    @Test
    void failedWriteTripsSavesNothing() {
        dao.writePhoto(new Photo("p1", null, null, T0));
        Trip good = new Trip("good", "Good", T0, T0, List.of("p1"));
        Trip bad = new Trip("bad", "Bad", T0, T0, List.of("ghost"));

        assertThrows(TripAccessException.class, () -> dao.writeTrips(List.of(good, bad)));

        assertNull(dao.getTripById("good"), "first trip should have been rolled back");
        assertTrue(dao.getTrips().isEmpty());
    }
}