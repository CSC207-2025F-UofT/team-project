package org.example.citywatch.use_case.road_dashboard;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.example.citywatch.entity.Coordinates;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.SavedLocation;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.test_support.InMemoryIncidentCache;
import org.example.citywatch.test_support.InMemoryProfileRepository;
import org.example.citywatch.use_case.gateway.IncidentSnapshot;
import org.example.citywatch.use_case.road_dashboard.RoadDashboardOutputData.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoadDashboardInteractorTest {
    private static final Instant NOW = Instant.parse("2026-12-03T17:00:00Z");
    private static final Coordinates CAMPUS = new Coordinates(43.6600, -79.3957);
    private static final Coordinates STATION = new Coordinates(43.6800, -79.3957);

    // Exercise the real filter and ranker with controlled data and time.
    private final InMemoryIncidentCache cache = new InMemoryIncidentCache();
    private final InMemoryProfileRepository profiles = new InMemoryProfileRepository();
    private final RecordingOutput output = new RecordingOutput();
    private final RoadDashboardInteractor interactor = new RoadDashboardInteractor(
            profiles, cache, new NearbyRoadRestrictionFilter(cache, profiles),
            new RoadRestrictionRanker(), Clock.fixed(NOW, ZoneOffset.UTC), output);

    @Test
    void promptsForSavedLocationsWhenTheProfileIsEmpty() {
        load(Optional.empty(), Optional.empty());

        assertEquals(State.NO_SAVED_LOCATIONS, output.page.state);
        assertTrue(output.page.ranked.isEmpty());
    }

    @Test
    void distinguishesNoSnapshotFromAnEmptySuccessfulSnapshot() throws Exception {
        saveLocations();

        load(Optional.empty(), Optional.empty());
        assertEquals(State.REPORTS_NOT_LOADED, output.page.state);
        assertTrue(output.page.lastRetrievedAt.isEmpty());

        // A successful refresh can legitimately return zero road restrictions.
        cache.commit(new IncidentSnapshot(IncidentSource.TORONTO_ROAD, NOW, List.of()), List.of());
        load(Optional.empty(), Optional.empty());
        assertEquals(State.NO_MATCHES, output.page.state);
        assertEquals(Optional.of(NOW), output.page.lastRetrievedAt);
    }

    @Test
    void preservesRankingAndTheMatchInformationForDetails() throws Exception {
        saveLocations();

        // The feed puts the farther report first. The ranking should reverse that order.
        cache.commit(new IncidentSnapshot(IncidentSource.TORONTO_ROAD, NOW, List.of(
                road("farther", "HAZARD", new Coordinates(43.6620, -79.3957)),
                road("closer", "CONSTRUCTION", CAMPUS))), List.of());

        load(Optional.empty(), Optional.empty());

        assertEquals(State.RESULTS, output.page.state);
        assertEquals(List.of("closer", "farther"), ids());

        // A row must retain the key and the exact match used to rank it.
        NearbyRoadRestrictionMatch first = output.page.ranked.get(0).getMatch();
        assertEquals(new IncidentKey(IncidentSource.TORONTO_ROAD, "closer"),
                first.getIncident().getKey());
        assertEquals("campus", first.getMatchedLocation().getId());
        assertEquals(0.0, first.getDistanceMetres(), 1e-9);
    }

    @Test
    void changingLocationAndCategoryReloadsTheResults() throws Exception {
        saveLocations();
        cache.commit(new IncidentSnapshot(IncidentSource.TORONTO_ROAD, NOW, List.of(
                road("campus-work", "CONSTRUCTION", CAMPUS),
                road("campus-hazard", "HAZARD", CAMPUS),
                road("station-hazard", "HAZARD", STATION))), List.of());

        load(Optional.of("campus"), Optional.of("CONSTRUCTION"));
        assertEquals(List.of("campus-work"), ids());

        load(Optional.of("station"), Optional.of("HAZARD"));
        assertEquals(List.of("station-hazard"), ids());

        load(Optional.of("station"), Optional.of("CONSTRUCTION"));
        assertEquals(State.NO_MATCHES, output.page.state);
    }

    private void saveLocations() throws Exception {
        profiles.save(UserProfile.empty("local").withSavedLocations(List.of(
                new SavedLocation("campus", "Campus", CAMPUS, 500),
                new SavedLocation("station", "Station", STATION, 500))));
    }

    private void load(Optional<String> location, Optional<String> category) {
        interactor.load(new RoadDashboardInputData(location, category));
    }

    private List<String> ids() {
        return output.page.ranked.stream()
                .map(row -> row.getMatch().getIncident().getKey().getSourceRecordId())
                .collect(Collectors.toList());
    }

    private static Incident road(String id, String category, Coordinates coordinates) {
        return Incident.builder(new IncidentKey(IncidentSource.TORONTO_ROAD, id), id)
                .coordinates(coordinates).category(category).reportedAt(NOW).build();
    }

    // Capture the output so the assertions can inspect it without opening a window.
    private static final class RecordingOutput implements RoadDashboardOutputBoundary {
        private RoadDashboardOutputData page;

        @Override
        public void present(RoadDashboardOutputData data) {
            page = data;
        }

        @Override
        public void presentError(String message) {
            throw new AssertionError(message);
        }
    }
}