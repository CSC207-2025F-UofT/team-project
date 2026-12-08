package use_case.view_stats;

import data_access.InMemoryUserDataAccessObject;
import entity.Geolocation;
import entity.GeolocationPoint;
import entity.Route;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewStatsInteractorTest {
    private InMemoryUserDataAccessObject dataAccess;
    private ViewStatsInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new InMemoryUserDataAccessObject();
        for (String name : List.of("alice", "bob_bikes", "carol")) {
            dataAccess.save(new User(name, "hash"));
        }
        interactor = new ViewStatsInteractor(dataAccess);
    }

    /** A route whose points are recorded at the given times; runDuration is the distance in metres. */
    private static Route route(int distanceMeters, String... timestamps) {
        List<GeolocationPoint> points = new ArrayList<>();
        for (String time : timestamps) {
            points.add(new GeolocationPoint(new Geolocation(37.7749, -122.4194), Instant.parse(time)));
        }
        return new Route("id", "Test route", List.of(), points, distanceMeters, 1);
    }

    @Test
    void matchesTheTeamsMorningRiverLoopTestData() {
        dataAccess.addSavedRoute("alice", route(1845,
                "2026-12-01T07:00:00Z", "2026-12-01T07:10:00Z", "2026-12-01T07:20:00Z"));

        UserStats you = interactor.execute("alice").you();
        assertEquals(1, you.streakDays());
        assertEquals(1845, you.totalDistanceMeters());
        assertEquals(20 * 60, you.totalTimeSeconds());
    }

    @Test
    void addsUpAllSavedRoutes() {
        dataAccess.addSavedRoute("alice", route(1000, "2026-12-01T07:00:00Z", "2026-12-01T07:15:00Z"));
        dataAccess.addSavedRoute("alice", route(2500, "2026-12-02T18:00:00Z", "2026-12-02T18:30:00Z"));

        UserStats you = interactor.execute("alice").you();
        assertEquals(3500, you.totalDistanceMeters());
        assertEquals(45 * 60, you.totalTimeSeconds());
    }

    @Test
    void noSavedRoutesMeansZeroButStreakIsStillOne() {
        UserStats you = interactor.execute("alice").you();
        assertEquals(1, you.streakDays());
        assertEquals(0, you.totalDistanceMeters());
        assertEquals(0, you.totalTimeSeconds());
    }

    @Test
    void routeWithOnlyOnePointAddsDistanceButNoTime() {
        dataAccess.addSavedRoute("alice", route(800, "2026-12-01T07:00:00Z"));

        UserStats you = interactor.execute("alice").you();
        assertEquals(800, you.totalDistanceMeters());
        assertEquals(0, you.totalTimeSeconds());
    }

    @Test
    void includesEachFriendsStats() {
        dataAccess.addFriend("alice", "bob_bikes");
        dataAccess.addFriend("alice", "carol");
        dataAccess.addSavedRoute("bob_bikes", route(1845, "2026-12-01T07:00:00Z", "2026-12-01T07:20:00Z"));

        List<UserStats> friends = interactor.execute("alice").friends();
        assertEquals(2, friends.size());
        assertEquals("bob_bikes", friends.get(0).username());
        assertEquals(1845, friends.get(0).totalDistanceMeters());
        assertEquals("carol", friends.get(1).username());
        assertEquals(0, friends.get(1).totalDistanceMeters());
    }

    @Test
    void noFriendsGivesEmptyList() {
        assertTrue(interactor.execute("alice").friends().isEmpty());
    }
}
