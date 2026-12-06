package use_case.map;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import data_access.InMemoryDataAccessObject;

import use_case.map.input_data.SelectWaypointInputData;
import use_case.map.input_data.SelectedTripInputData;
import use_case.map.output_data.TripPoint;
import use_case.map.output_data.TripRoute;
import use_case.map.output_data.TripSummary;

import entity.Location;
import entity.LocationInfo;
import entity.Photo;
import entity.Trip;

class MapInteractorTest {

    private InMemoryDataAccessObject dao;
    private CapturingMapPresenter presenter;
    private MapInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryDataAccessObject();
        presenter = new CapturingMapPresenter();
        interactor = new MapInteractor(dao, dao, presenter);
    }

    private static LocalDateTime day(int d) {
        return LocalDateTime.of(2025, 5, d, 12, 0);
    }

    private static Photo photo(String id, double lat, double lon, LocalDateTime time) {
        return new Photo(id, null, new Location(lat, lon), time);
    }

    private static Photo photoWithoutLocation(String id, LocalDateTime time) {
        return new Photo(id, null, null, time);
    }

    private void addTrip(String id, String name, Photo... photos) {
        Trip trip = new Trip(id, name, null, null);
        for (Photo p : photos) {
            dao.writePhoto(p);
            trip.addPhoto(p);
        }
        dao.writeTrip(trip);
    }

    private static List<String> photoIds(TripRoute route) {
        return route.points().stream().map(TripPoint::photoId).toList();
    }

    @Test
    void tripOptionsListEveryTripInStoredOrder() {
        addTrip("a", "Trip A", photo("p1", 1, 1, day(1)));
        addTrip("b", "Trip B", photo("p2", 2, 2, day(2)));

        interactor.updateTripOptions();

        assertEquals(List.of(new TripSummary("a", "Trip A"), new TripSummary("b", "Trip B")),
                presenter.tripOptions.summaries());
        assertNull(presenter.error);
    }

    @Test
    void tripOptionsAreEmptyWhenThereAreNoTrips() {
        interactor.updateTripOptions();

        assertTrue(presenter.tripOptions.summaries().isEmpty());
    }

    @Test
    void tripOptionsReportErrorWhenTripsCannotBeRead() {
        dao.setTripReadFailMode(true);

        interactor.updateTripOptions();

        assertNull(presenter.tripOptions);
        assertTrue(presenter.error.contains("Trip read failed"));
    }

    @Test
    void selectingATripShowsOnlyThatTripAsOneRoute() {
        addTrip("a", "Trip A", photo("a1", 1, 1, day(1)), photo("a2", 2, 2, day(2)));
        addTrip("b", "Trip B", photo("b1", 3, 3, day(3)));

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertEquals(new TripSummary("a", "Trip A"), presenter.map.selectedTrip());
        assertEquals(1, presenter.map.routes().size());
        TripRoute route = presenter.map.routes().getFirst();
        assertEquals("a", route.tripId());
        assertEquals(List.of("a1", "a2"), photoIds(route));
    }

    @Test
    void routePointsCarryTheirTripAndCoordinates() {
        addTrip("a", "Trip A", photo("a1", 43.5, -80.2, day(1)));

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertEquals(List.of(new TripPoint("a", "a1", 43.5, -80.2)), presenter.map.routes().getFirst().points());
    }

    @Test
    void routePointsAreSortedByTimeEvenIfStoredOutOfOrder() {
        addTrip("a", "Trip A", photo("late", 3, 3, day(3)), photo("early", 1, 1, day(1)),
                photo("middle", 2, 2, day(2)));

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertEquals(List.of("early", "middle", "late"), photoIds(presenter.map.routes().getFirst()));
    }

    @Test
    void undatedPhotosGoLastAndKeepTheirStoredOrder() {
        addTrip("a", "Trip A", photo("undated1", 1, 1, null), photo("late", 3, 3, day(3)),
                photo("undated2", 4, 4, null), photo("early", 2, 2, day(1)));

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertEquals(List.of("early", "late", "undated1", "undated2"), photoIds(presenter.map.routes().getFirst()));
    }

    @Test
    void photosSharingATimestampKeepTheirStoredOrder() {
        addTrip("a", "Trip A", photo("first", 1, 1, day(1)), photo("second", 2, 2, day(1)),
                photo("third", 3, 3, day(1)));

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertEquals(List.of("first", "second", "third"), photoIds(presenter.map.routes().getFirst()));
    }

    @Test
    void photosWithoutALocationAreLeftOutOfTheRoute() {
        addTrip("a", "Trip A", photo("a1", 1, 1, day(1)), photoWithoutLocation("nowhere", day(2)),
                photo("a2", 2, 2, day(3)));

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertEquals(List.of("a1", "a2"), photoIds(presenter.map.routes().getFirst()));
    }

    @Test
    void tripWithNoLocatedPhotosGivesAnEmptyRoute() {
        addTrip("a", "Trip A", photoWithoutLocation("nowhere", day(1)));

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertEquals(1, presenter.map.routes().size());
        assertTrue(presenter.map.routes().getFirst().points().isEmpty());
    }

    @Test
    void selectingAllTripsGivesOneSeparateRoutePerTrip() {
        addTrip("a", "Trip A", photo("a1", 1, 1, day(1)), photo("a2", 2, 2, day(2)));
        addTrip("b", "Trip B", photo("b1", 3, 3, day(3)), photo("b2", 4, 4, day(4)));

        interactor.selectTrip(new SelectedTripInputData(null));

        assertEquals(new TripSummary(null, "All"), presenter.map.selectedTrip());
        List<TripRoute> routes = presenter.map.routes();
        assertEquals(2, routes.size());
        assertEquals("a", routes.get(0).tripId());
        assertEquals(List.of("a1", "a2"), photoIds(routes.get(0)));
        assertEquals("b", routes.get(1).tripId());
        assertEquals(List.of("b1", "b2"), photoIds(routes.get(1)));
    }

    @Test
    void tripsDoNotShareOrMixPointsEvenWhenTheirTimesInterleave() {
        addTrip("a", "Trip A", photo("a1", 1, 1, day(1)), photo("a2", 2, 2, day(3)));
        addTrip("b", "Trip B", photo("b1", 3, 3, day(2)), photo("b2", 4, 4, day(4)));

        interactor.selectTrip(new SelectedTripInputData(null));

        List<TripRoute> routes = presenter.map.routes();
        assertTrue(routes.get(0).points().stream().allMatch(p -> p.tripId().equals("a")));
        assertTrue(routes.get(1).points().stream().allMatch(p -> p.tripId().equals("b")));
        assertEquals(List.of("a1", "a2"), photoIds(routes.get(0)));
        assertEquals(List.of("b1", "b2"), photoIds(routes.get(1)));
    }

    @Test
    void eachTripIsSortedIndependentlyWhenShowingAllTrips() {
        addTrip("a", "Trip A", photo("a2", 2, 2, day(5)), photo("a1", 1, 1, day(1)));
        addTrip("b", "Trip B", photo("b2", 4, 4, day(6)), photo("b1", 3, 3, day(2)));

        interactor.selectTrip(new SelectedTripInputData(null));

        assertEquals(List.of("a1", "a2"), photoIds(presenter.map.routes().get(0)));
        assertEquals(List.of("b1", "b2"), photoIds(presenter.map.routes().get(1)));
    }

    @Test
    void selectingAllTripsWithNoTripsGivesNoRoutes() {
        interactor.selectTrip(new SelectedTripInputData(null));

        assertTrue(presenter.map.routes().isEmpty());
        assertEquals(new TripSummary(null, "All"), presenter.map.selectedTrip());
    }

    @Test
    void selectTripReportsErrorWhenTripCannotBeRead() {
        dao.setTripReadFailMode(true);

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertNull(presenter.map);
        assertTrue(presenter.error.contains("Trip read failed"));
    }

    @Test
    void selectAllTripsReportsErrorWhenTripsCannotBeRead() {
        dao.setTripReadFailMode(true);

        interactor.selectTrip(new SelectedTripInputData(null));

        assertNull(presenter.map);
        assertTrue(presenter.error.contains("Trip read failed"));
    }

    @Test
    void selectTripReportsErrorWhenPhotosCannotBeRead() {
        addTrip("a", "Trip A", photo("a1", 1, 1, day(1)));
        dao.setPhotoReadFailMode(true);

        interactor.selectTrip(new SelectedTripInputData("a"));

        assertNull(presenter.map);
        assertTrue(presenter.error.contains("Photo read failed"));
    }

    @Test
    void selectAllTripsReportsErrorWhenPhotosCannotBeRead() {
        addTrip("a", "Trip A", photo("a1", 1, 1, day(1)));
        dao.setPhotoReadFailMode(true);

        interactor.selectTrip(new SelectedTripInputData(null));

        assertNull(presenter.map);
        assertTrue(presenter.error.contains("Photo read failed"));
    }

    @Test
    void selectingAWaypointPresentsItsDetails() {
        LocationInfo info = new LocationInfo("Guelph", null, "Ontario", "Canada", "North America");
        Photo p = new Photo("p1", null, new Location(43.5, -80.2, info), day(2));
        addTrip("a", "Trip A", p);

        interactor.selectWaypoint(new SelectWaypointInputData("a", "p1"));

        assertEquals("p1", presenter.locationDetails.photoId());
        assertEquals("Trip A", presenter.locationDetails.tripName());
        assertEquals(43.5, presenter.locationDetails.latitude());
        assertEquals(-80.2, presenter.locationDetails.longitude());
        assertEquals("Canada", presenter.locationDetails.placeName());
        assertEquals(day(2), presenter.locationDetails.time());
        assertNull(presenter.error);
    }

    @Test
    void selectWaypointReportsErrorWhenTripCannotBeRead() {
        dao.setTripReadFailMode(true);

        interactor.selectWaypoint(new SelectWaypointInputData("a", "p1"));

        assertNull(presenter.locationDetails);
        assertTrue(presenter.error.contains("Trip read failed"));
    }

    @Test
    void selectWaypointReportsErrorWhenPhotoCannotBeRead() {
        addTrip("a", "Trip A", photo("p1", 1, 1, day(1)));
        dao.setPhotoReadFailMode(true);

        interactor.selectWaypoint(new SelectWaypointInputData("a", "p1"));

        assertNull(presenter.locationDetails);
        assertTrue(presenter.error.contains("Photo read failed"));
    }
}
