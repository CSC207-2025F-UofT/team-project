package org.accessgraph.use_case.street_route;

import org.accessgraph.entity.Connection;
import org.accessgraph.entity.Station;
import org.accessgraph.entity.StreetRoute;
import org.accessgraph.entity.TransitNetwork;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The interactor is tested with a fake routing service and a fake presenter: no network, no Swing. */
class StreetRouteInteractorTest {
    private final List<String> shown = new ArrayList<>();
    private final List<double[]> asked = new ArrayList<>();
    private StreetRouteOutputData success;

    private final StreetRouteOutputBoundary presenter = new StreetRouteOutputBoundary() {
        @Override public void prepareWaitingView(TravelMode mode) { shown.add("waiting " + mode); }
        @Override public void prepareSuccessView(StreetRouteOutputData outputData) {
            success = outputData;
            shown.add("success");
        }
        @Override public void prepareFailView(String errorMessage) { shown.add("fail: " + errorMessage); }
    };

    private static TransitNetwork network() {
        List<Station> stations = List.of(station("1", "Union", 43.6453, -79.3806), station("2", "King", 43.6490, -79.3778));
        return new TransitNetwork(stations, List.of(new Connection("1", "2", "Line 1", 2),
                new Connection("2", "1", "Line 1", 2)));
    }

    private static Station station(String id, String name, double latitude, double longitude) {
        return new Station(id, name, latitude, longitude, Station.Accessibility.CONFIRMED,
                URI.create("https://www.ttc.ca/subway-stations/x"), LocalDate.of(2026, 11, 9));
    }

    private void run(StreetRouteGateway gateway, String from, String to, TravelMode mode) {
        TransitNetwork network = network();
        new StreetRouteInteractor(() -> network, gateway, presenter).execute(new StreetRouteInputData(from, to, mode));
    }

    private StreetRoute route(TravelMode mode, double fromLatitude, double fromLongitude, double toLatitude,
                              double toLongitude) {
        asked.add(new double[]{mode.ordinal(), fromLatitude, fromLongitude, toLatitude, toLongitude});
        return new StreetRoute(480, 360, List.of(fromLatitude, 43.647, toLatitude), List.of(fromLongitude, -79.379, toLongitude));
    }

    @Test
    void asksForARouteBetweenTheTwoStationsAndPassesItOn() {
        run(this::route, "1", "2", TravelMode.WALK);

        // The passenger is told the search has begun before the answer comes back.
        assertEquals(List.of("waiting WALK", "success"), shown);
        assertArrayEquals(new double[]{TravelMode.WALK.ordinal(), 43.6453, -79.3806, 43.6490, -79.3778}, asked.get(0));
        assertEquals(TravelMode.WALK, success.getMode());
        assertEquals("Union", success.getOriginName());
        assertEquals("King", success.getDestinationName());
        assertEquals(480, success.getMetres());
        assertEquals(360, success.getSeconds());
        assertEquals(List.of(43.6453, 43.647, 43.6490), success.getLatitudes());
        assertEquals(List.of(-79.3806, -79.379, -79.3778), success.getLongitudes());

        run(this::route, "2", "1", TravelMode.DRIVE);
        assertEquals(TravelMode.DRIVE, success.getMode());
        assertEquals("King", success.getOriginName());
    }

    @Test
    void refusesAJourneyThatCannotBeRoutedWithoutAskingTheService() {
        run(this::route, null, "2", TravelMode.WALK);
        run(this::route, "1", "1", TravelMode.WALK);
        run(this::route, "1", "999", TravelMode.DRIVE);

        assertEquals(List.of("fail: Choose both a starting station and a destination.",
                "fail: The starting station and destination are the same.",
                "fail: That station is not supported yet."), shown);
        assertTrue(asked.isEmpty());
    }

    @Test
    void reportsWhatWentWrongWithTheService() {
        run((mode, a, b, c, d) -> { throw new IOException("There is no street route between those stations."); },
                "1", "2", TravelMode.WALK);
        run((mode, a, b, c, d) -> { throw new IOException(); }, "1", "2", TravelMode.WALK);

        assertEquals(List.of("waiting WALK", "fail: There is no street route between those stations.", "waiting WALK",
                "fail: The street route could not be found. Try again later."), shown);
    }

    @Test
    void aStoppedSearchSaysSoAndLeavesTheThreadMarkedInterrupted() {
        run((mode, a, b, c, d) -> { throw new InterruptedException(); }, "1", "2", TravelMode.DRIVE);

        assertEquals(List.of("waiting DRIVE", "fail: The search for a street route was stopped."), shown);
        assertTrue(Thread.interrupted(), "the interruption is passed on, and cleared here for the next test");
    }

    @Test
    void aStreetRouteNeedsACourse() {
        assertThrows(IllegalArgumentException.class, () -> new StreetRoute(10, 10, List.of(43.6), List.of(-79.3)));
        assertThrows(IllegalArgumentException.class, () -> new StreetRoute(-1, 10, List.of(43.6, 43.7), List.of(-79.3, -79.4)));
        assertThrows(IllegalArgumentException.class,
                () -> new StreetRoute(10, Double.NaN, List.of(43.6, 43.7), List.of(-79.3, -79.4)));
    }
}
