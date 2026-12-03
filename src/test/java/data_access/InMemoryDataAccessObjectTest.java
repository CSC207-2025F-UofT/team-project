package data_access;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import use_case.PhotoAccessException;
import use_case.TripAccessException;

import entity.Photo;
import entity.Trip;

class InMemoryDataAccessObjectTest extends DataAccessContractTest<InMemoryDataAccessObject> {

    @Override
    protected InMemoryDataAccessObject createDao(Path dir) {
        return new InMemoryDataAccessObject();
    }

    // Fail modes only exist on the in-memory DAO.
    @Test
    void failedOperationsThrow() {
        dao.setPhotoReadFailMode(true);
        dao.setTripWriteFailMode(true);

        assertThrows(PhotoAccessException.class, () -> dao.getPhotos());
        assertThrows(TripAccessException.class, () -> dao.writeTrip(new Trip("t", "Trip", null, null)));
    }

    // The in-memory DAO tolerates dangling photo ids; SQLite rejects them.
    @Test
    void getPhotosByTripIdSkipsUnknownIds() {
        Photo known = new Photo("p1", null, null, T0);
        dao.writePhoto(known);
        Trip trip = new Trip("t1", "Trip", null, null);
        trip.addPhoto(known);
        trip.addPhoto(new Photo("ghost", null, null, T0));
        dao.writeTrip(trip);

        assertEquals(List.of(known), dao.getPhotosByTripId("t1"));
    }
}
