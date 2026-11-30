package data_access;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import data_access.image.ImageResolver;
import entity.ImageType;
import entity.Location;
import entity.LocationInfo;
import entity.Photo;
import entity.Trip;
import use_case.PhotoAccessInterface;
import use_case.TripAccessInterface;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Behaviour every DAO must have. Each subclass runs all of these tests
 * against its own implementation.
 */
abstract class DataAccessContractTest<T extends TripAccessInterface & PhotoAccessInterface> {
    protected static final LocalDateTime T0 = LocalDateTime.of(2025, 1, 1, 12, 0);
    protected static final LocationInfo MONTREAL =
        new LocationInfo("Montreal", null, "Quebec", "Canada", "North America", "Mount Royal");

    @TempDir
    protected Path tempDir;

    protected T dao;

    /** Builds a fresh, empty DAO. File-backed implementations should store their data under {@code dir}. */
    protected abstract T createDao(Path dir);

    @BeforeEach
    void setUp() {
        dao = createDao(tempDir);
    }

    protected static void assertTripEquals(Trip expected, Trip actual) {
        assertNotNull(actual, "trip " + expected.getId() + " missing");
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getStartTime(), actual.getStartTime());
        assertEquals(expected.getEndTime(), actual.getEndTime());
        assertEquals(expected.getPhotoIds(), actual.getPhotoIds());
    }

    protected static void assertPhotoEquals(Photo expected, Photo actual) {
        assertNotNull(actual, "photo " + expected.getId() + " missing");
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getType(), actual.getType());
        assertEquals(expected.getTime(), actual.getTime());
        assertLocationEquals(expected.getLocation(), actual.getLocation());
    }

    private static void assertLocationEquals(Location expected, Location actual) {
        if (expected == null) {
            assertNull(actual);
            return;
        }
        assertNotNull(actual);
        assertEquals(expected.getLatitude(), actual.getLatitude());
        assertEquals(expected.getLongitude(), actual.getLongitude());

        LocationInfo e = expected.getInfo();
        LocationInfo a = actual.getInfo();
        if (e == null) {
            assertNull(a);
            return;
        }
        assertNotNull(a);
        assertEquals(e.getCity(), a.getCity());
        assertEquals(e.getCounty(), a.getCounty());
        assertEquals(e.getState(), a.getState());
        assertEquals(e.getCountry(), a.getCountry());
        assertEquals(e.getContinent(), a.getContinent());
        assertEquals(e.getLandmark(), a.getLandmark());
    }

    protected static List<String> idsOf(List<Photo> photos) {
        return photos.stream().map(Photo::getId).toList();
    }

    @Test
    void writeThenGetTrip() {
        Trip trip = new Trip("t1", "Trip", T0, T0);
        dao.writeTrip(trip);
        assertTripEquals(trip, dao.getTripById("t1"));
    }

    @Test
    void writeThenGetPhoto() {
        Photo photo = new Photo("p1", null, null, T0);
        dao.writePhoto(photo);
        assertPhotoEquals(photo, dao.getPhotoById("p1"));
    }

    @Test
    void missingIdsAreNull() {
        assertNull(dao.getTripById("nope"));
        assertNull(dao.getPhotoById("nope"));
    }

    @Test
    void unknownTripHasNoPhotos() {
        assertTrue(dao.getPhotosByTripId("nope").isEmpty());
    }

    @Test
    void writeTripsAndWritePhotosStoreEverything() {
        dao.writeTrips(List.of(new Trip("a", "A", T0, T0), new Trip("b", "B", T0, T0)));
        dao.writePhotos(List.of(new Photo("p1", null, null, T0), new Photo("p2", null, null, T0)));

        assertEquals(2, dao.getTrips().size());
        assertEquals(2, dao.getPhotos().size());
    }

    @Test
    void writingSameIdReplaces() {
        dao.writeTrip(new Trip("t1", "Old name", T0, T0));
        Trip renamed = new Trip("t1", "New name", T0, T0);
        dao.writeTrip(renamed);

        assertEquals(1, dao.getTrips().size());
        assertTripEquals(renamed, dao.getTripById("t1"));
    }

    @Test
    void rewritingTripReplacesPhotoList() {
        dao.writePhotos(List.of(new Photo("a", null, null, T0), new Photo("b", null, null, T0)));
        dao.writeTrip(new Trip("t1", "Trip", T0, T0, List.of("a", "b")));

        dao.writeTrip(new Trip("t1", "Trip", T0, T0, List.of("b")));

        assertEquals(List.of("b"), dao.getTripById("t1").getPhotoIds());
        assertEquals(List.of("b"), idsOf(dao.getPhotosByTripId("t1")));
    }

    @Test
    void photoOrderIsPreserved() {
        dao.writePhotos(List.of(
            new Photo("a", null, null, T0), new Photo("b", null, null, T0), new Photo("c", null, null, T0)));
        dao.writeTrip(new Trip("t1", "Trip", T0, T0, List.of("c", "a", "b")));

        assertEquals(List.of("c", "a", "b"), dao.getTripById("t1").getPhotoIds());
        assertEquals(List.of("c", "a", "b"), idsOf(dao.getPhotosByTripId("t1")));
    }

    @Test
    void deleteTripKeepsPhotos() {
        Photo p = new Photo("p1", null, null, T0);
        dao.writePhoto(p);
        Trip trip = new Trip("t1", "Trip", null, null);
        trip.addPhoto(p);
        dao.writeTrip(trip);

        dao.deleteTripById("t1");

        assertNull(dao.getTripById("t1"));
        assertPhotoEquals(p, dao.getPhotoById("p1"));
    }

    @Test
    void deletingMissingTripDoesNotThrow() {
        dao.deleteTripById("nope");
        assertNull(dao.getTripById("nope"));
    }

    @Test
    void getTripsReturnsCopyInInsertionOrder() {
        dao.writeTrip(new Trip("a", "A", T0, T0));
        dao.writeTrip(new Trip("b", "B", T0, T0));

        List<Trip> all = dao.getTrips();
        assertEquals("a", all.get(0).getId());
        assertEquals("b", all.get(1).getId());

        all.clear();
        assertEquals(2, dao.getTrips().size());
    }

    @Test
    void photoWithNoOptionalFieldsRoundTrips() {
        Photo photo = new Photo("p1", null, null, null);
        dao.writePhoto(photo);
        assertPhotoEquals(photo, dao.getPhotoById("p1"));
    }

    @Test
    void locationWithoutInfoRoundTrips() {
        Photo photo = new Photo("p1", ImageType.PNG, new Location(45.5, -73.6), T0);
        dao.writePhoto(photo);
        assertPhotoEquals(photo, dao.getPhotoById("p1"));
    }

    @Test
    void fullLocationInfoRoundTrips() {
        Photo photo = new Photo("p1", ImageType.JPEG, new Location(45.5, -73.6, MONTREAL), T0);
        dao.writePhoto(photo);
        assertPhotoEquals(photo, dao.getPhotoById("p1"));
    }

    @Test
    void zeroCoordinatesAreNotTreatedAsMissing() {
        Photo photo = new Photo("p1", null, new Location(0.0, 0.0), T0);
        dao.writePhoto(photo);
        assertPhotoEquals(photo, dao.getPhotoById("p1"));
    }

    @Test
    void tripWithNullTimesRoundTrips() {
        Trip trip = new Trip("t1", "Trip", null, null);
        dao.writeTrip(trip);
        assertTripEquals(trip, dao.getTripById("t1"));
    }

    @Test
    void sampleDataBuildsConsistentTripsAndCopiesImages() {
        StorageResolver storage = new StorageResolver();
        storage.setDirectory(tempDir.resolve("storage"));
        ImageResolver resolver = new ImageResolver(storage);

        SampleData.populate(dao, dao, resolver);

        assertEquals(5, dao.getTrips().size());
        for (Trip trip : dao.getTrips()) {
            List<Photo> photos = dao.getPhotosByTripId(trip.getId());
            assertFalse(photos.isEmpty());
            assertEquals(photos.get(0).getTime(), trip.getStartTime());
            assertEquals(photos.get(photos.size() - 1).getTime(), trip.getEndTime());
            for (Photo photo : photos) {
                assertTrue(Files.exists(resolver.getImagePath(photo)), "missing image for " + photo.getId());
            }
        }
    }
}