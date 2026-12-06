package interface_adapter.map;

import java.awt.Color;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import use_case.map.output_data.MapOutputData;
import use_case.map.output_data.TripPoint;
import use_case.map.output_data.TripRoute;
import use_case.map.output_data.TripSummary;

class MapPresenterTest {

    private MapViewModel viewModel;
    private MapPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new MapViewModel();
        presenter = new MapPresenter(viewModel);
    }

    private static TripRoute route(String tripId, TripPoint... points) {
        return new TripRoute(tripId, List.of(points));
    }

    @Test
    void separateTripsProduceSeparateRoutesInOrder() {
        TripRoute a = route("a", new TripPoint("a", "p1", 1, 1), new TripPoint("a", "p2", 2, 2));
        TripRoute b = route("b", new TripPoint("b", "p3", 3, 3), new TripPoint("b", "p4", 4, 4));

        presenter.presentMap(new MapOutputData(List.of(a, b), new TripSummary(null, "All")));

        List<RouteData> routes = viewModel.getState().getRoutes();
        assertEquals(2, routes.size());
        assertEquals("a", routes.get(0).tripId());
        assertEquals(List.of(new RoutePoint(1, 1), new RoutePoint(2, 2)), routes.get(0).points());
        assertEquals("b", routes.get(1).tripId());
        assertEquals(List.of(new RoutePoint(3, 3), new RoutePoint(4, 4)), routes.get(1).points());
    }

    @Test
    void waypointsIncludeEveryPointOfEveryRoute() {
        TripRoute a = route("a", new TripPoint("a", "p1", 1, 1), new TripPoint("a", "p2", 2, 2));
        TripRoute b = route("b", new TripPoint("b", "p3", 3, 3));

        presenter.presentMap(new MapOutputData(List.of(a, b), new TripSummary(null, "All")));

        List<WaypointData> waypoints = viewModel.getState().getWaypoints();
        assertEquals(List.of("p1", "p2", "p3"), waypoints.stream().map(WaypointData::photoId).toList());
        assertEquals(List.of("a", "a", "b"), waypoints.stream().map(WaypointData::tripId).toList());
    }

    @Test
    void singlePointTripHasAWaypointButNoRoute() {
        presenter.presentMap(
                new MapOutputData(List.of(route("a", new TripPoint("a", "p1", 1, 1))), new TripSummary("a", "Trip A")));

        assertTrue(viewModel.getState().getRoutes().isEmpty());
        assertEquals(1, viewModel.getState().getWaypoints().size());
    }

    @Test
    void emptyTripHasNeitherRouteNorWaypoints() {
        presenter.presentMap(new MapOutputData(List.of(route("a")), new TripSummary("a", "Trip A")));

        assertTrue(viewModel.getState().getRoutes().isEmpty());
        assertTrue(viewModel.getState().getWaypoints().isEmpty());
    }

    @Test
    void routeAndWaypointsOfATripShareTheSameColour() {
        TripRoute a = route("a", new TripPoint("a", "p1", 1, 1), new TripPoint("a", "p2", 2, 2));

        presenter.presentMap(new MapOutputData(List.of(a), new TripSummary("a", "Trip A")));

        Color routeColor = viewModel.getState().getRoutes().getFirst().color();
        assertTrue(viewModel.getState().getWaypoints().stream().allMatch(w -> w.color().equals(routeColor)));
    }

    @Test
    void sameTripAlwaysGetsTheSameColour() {
        TripRoute a = route("a", new TripPoint("a", "p1", 1, 1), new TripPoint("a", "p2", 2, 2));

        presenter.presentMap(new MapOutputData(List.of(a), new TripSummary("a", "Trip A")));
        Color first = viewModel.getState().getRoutes().getFirst().color();
        presenter.presentMap(new MapOutputData(List.of(a), new TripSummary("a", "Trip A")));

        assertEquals(first, viewModel.getState().getRoutes().getFirst().color());
    }

    @Test
    void presentingANewMapReplacesThePreviousRoutes() {
        TripRoute a = route("a", new TripPoint("a", "p1", 1, 1), new TripPoint("a", "p2", 2, 2));
        TripRoute b = route("b", new TripPoint("b", "p3", 3, 3), new TripPoint("b", "p4", 4, 4));

        presenter.presentMap(new MapOutputData(List.of(a), new TripSummary("a", "Trip A")));
        presenter.presentMap(new MapOutputData(List.of(b), new TripSummary("b", "Trip B")));

        assertEquals(1, viewModel.getState().getRoutes().size());
        assertEquals("b", viewModel.getState().getRoutes().getFirst().tripId());
    }

    @Test
    void presentMapFiresRoutesAndWaypointsChanges() {
        java.util.List<String> fired = new java.util.ArrayList<>();
        viewModel.addPropertyChangeListener(evt -> fired.add(evt.getPropertyName()));

        presenter.presentMap(new MapOutputData(
                List.of(route("a", new TripPoint("a", "p1", 1, 1), new TripPoint("a", "p2", 2, 2))),
                new TripSummary("a", "Trip A")));

        assertTrue(fired.contains(MapViewModel.ROUTES_PROPERTY));
        assertTrue(fired.contains(MapViewModel.WAYPOINTS_PROPERTY));
    }

    @Test
    void presentMapRecordsTheSelectedTripOption() {
        presenter.presentMap(new MapOutputData(List.of(), new TripSummary("a", "Trip A")));

        assertEquals(new TripOption("a", "Trip A"), viewModel.getState().getSelectedTripOption());
    }
}
