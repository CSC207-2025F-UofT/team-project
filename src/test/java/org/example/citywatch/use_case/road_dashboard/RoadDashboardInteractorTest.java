package org.example.citywatch.use_case.road_dashboard;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.example.citywatch.entity.Coordinates;
import org.example.citywatch.entity.EffectivePeriod;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.SavedLocation;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.test_support.InMemoryIncidentCache;
import org.example.citywatch.test_support.InMemoryProfileRepository;
import org.example.citywatch.use_case.gateway.IncidentSnapshot;
import org.example.citywatch.use_case.road_dashboard.RoadDashboardOutputData.RankedRow;
import org.example.citywatch.use_case.road_dashboard.RoadDashboardOutputData.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoadDashboardInteractorTest {
    private static final Instant NOW = Instant.parse("2026-12-03T17:00:00Z");
    private static final Coordinates CAMPUS = new Coordinates(43.6600, -79.3957);
    private static final Coordinates STATION = new Coordinates(43.6800, -79.3957);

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
        assertTrue(output.page.locations.isEmpty());
        assertTrue(output.page.ranked.isEmpty());
    }

    @Test
    void distinguishesNoSnapshotFromAnEmptySuccessfulSnapshot() throws Exception {
        saveLocations();
        Optional<String> category = Optional.of("CONSTRUCTION");

        load(Optional.of("campus"), category);

        assertEquals(State.REPORTS_NOT_LOADED, output.page.state);
        assertTrue(output.page.lastRetrievedAt.isEmpty());
        assertEquals(List.of("CONSTRUCTION"), output.page.categories);
        assertEquals("campus", output.page.locations.get(0).id);
        assertEquals("Campus", output.page.locations.get(0).label);

        saveReports();
        load(Optional.of("campus"), category);

        assertEquals(State.NO_MATCHES, output.page.state);
        assertEquals(Optional.of(NOW), output.page.lastRetrievedAt);
        assertEquals(List.of("CONSTRUCTION"), output.page.categories);
    }

    @Test
    void preservesRankingAndTheMatchInformationForDetails() throws Exception {
        saveLocations();

        // The feed puts the farther report first. The closest should rank first.
        saveReports(
                road("farther", "HAZARD", new Coordinates(43.6620, -79.3957)),
                road("closer", "CONSTRUCTION", CAMPUS));

        load(Optional.empty(), Optional.empty());

        assertEquals(State.RESULTS, output.page.state);
        assertEquals(List.of("closer", "farther"), ids());

        RankedRow first = output.page.ranked.get(0);
        NearbyRoadRestrictionMatch match =
                interactor.findDisplayedMatch(first.sourceRecordId).orElseThrow();

        assertEquals(new IncidentKey(IncidentSource.TORONTO_ROAD, "closer"),
                match.getIncident().getKey());
        assertEquals("campus", match.getMatchedLocation().getId());
        assertEquals("Campus", first.matchedLocationLabel);
        assertEquals(0.0, first.distanceMetres, 1e-9);
        assertEquals(0.0, match.getDistanceMetres(), 1e-9);

        RankedRow farther = output.page.ranked.get(1);
        NearbyRoadRestrictionMatch fartherMatch =
                interactor.findDisplayedMatch(farther.sourceRecordId).orElseThrow();

        assertTrue(farther.distanceMetres > 0.0);
        assertEquals(fartherMatch.getDistanceMetres(), farther.distanceMetres, 0.0);
    }

    @Test
    void changingLocationAndCategoryReloadsTheResults() throws Exception {
        saveLocations();
        saveReports(
                road("campus-work", "CONSTRUCTION", CAMPUS),
                road("campus-hazard", "HAZARD", CAMPUS),
                road("station-hazard", "HAZARD", STATION));

        load(Optional.of("campus"), Optional.of("CONSTRUCTION"));

        assertEquals(List.of("campus-work"), ids());
        assertEquals(Optional.of("campus"), output.page.selectedLocationId);
        assertEquals(Optional.of("CONSTRUCTION"), output.page.selectedCategory);
        assertTrue(interactor.findDisplayedMatch("campus-work").isPresent());

        load(Optional.of("station"), Optional.of("HAZARD"));

        assertEquals(List.of("station-hazard"), ids());
        assertTrue(interactor.findDisplayedMatch("campus-work").isEmpty());
        assertTrue(interactor.findDisplayedMatch("station-hazard").isPresent());

        load(Optional.of("station"), Optional.of("CONSTRUCTION"));

        assertEquals(State.NO_MATCHES, output.page.state);
        assertTrue(interactor.findDisplayedMatch("station-hazard").isEmpty());
    }

    @Test
    void copiesReportFieldsAndPeriodsIntoTheOutputRow() throws Exception {
        saveLocations();
        Instant reported = NOW.minusSeconds(3600);
        Instant updated = NOW.minusSeconds(1800);
        Instant firstEnd = NOW.plusSeconds(3600);
        Instant secondStart = NOW.plusSeconds(7200);

        saveReports(Incident.builder(
                        new IncidentKey(IncidentSource.TORONTO_ROAD, "college-work"), "Lane closure")
                .coordinates(CAMPUS)
                .category("CONSTRUCTION")
                .street("College Street")
                .reportedAt(reported)
                .sourceUpdatedAt(updated)
                .effectivePeriods(List.of(
                        new EffectivePeriod(Optional.of(NOW), Optional.of(firstEnd)),
                        new EffectivePeriod(Optional.of(secondStart), Optional.empty())))
                .build());

        load(Optional.empty(), Optional.empty());

        RankedRow row = output.page.ranked.get(0);
        assertEquals("college-work", row.sourceRecordId);
        assertEquals("Lane closure", row.title);
        assertEquals(Optional.of("College Street"), row.street);
        assertEquals(Optional.of(reported), row.reportedAt);
        assertEquals(Optional.of(updated), row.sourceUpdatedAt);
        assertEquals(2, row.periods.size());
        assertEquals(Optional.of(NOW), row.periods.get(0).start);
        assertEquals(Optional.of(firstEnd), row.periods.get(0).end);
        assertEquals(Optional.of(secondStart), row.periods.get(1).start);
        assertTrue(row.periods.get(1).end.isEmpty());
    }

    @Test
    void fallsBackToAllLocationsWhenTheSelectedLocationIsDeleted() throws Exception {
        saveLocations();
        saveReports(
                road("campus-work", "CONSTRUCTION", CAMPUS),
                road("station-work", "CONSTRUCTION", STATION));

        load(Optional.of("campus"), Optional.empty());
        assertEquals(List.of("campus-work"), ids());

        profiles.save(UserProfile.empty("local").withSavedLocations(List.of(
                new SavedLocation("station", "Station", STATION, 500))));
        load(Optional.of("campus"), Optional.empty());

        assertTrue(output.page.selectedLocationId.isEmpty());
        assertEquals(List.of("station-work"), ids());
    }

    private void saveLocations() throws Exception {
        profiles.save(UserProfile.empty("local").withSavedLocations(List.of(
                new SavedLocation("campus", "Campus", CAMPUS, 500),
                new SavedLocation("station", "Station", STATION, 500))));
    }

    private void saveReports(Incident... reports) throws Exception {
        cache.commit(new IncidentSnapshot(IncidentSource.TORONTO_ROAD, NOW, List.of(reports)),
                List.of());
    }

    private void load(Optional<String> location, Optional<String> category) {
        interactor.load(new RoadDashboardInputData(location, category));
    }

    private List<String> ids() {
        return output.page.ranked.stream()
                .map(row -> row.sourceRecordId)
                .collect(Collectors.toList());
    }

    private static Incident road(String id, String category, Coordinates coordinates) {
        return Incident.builder(new IncidentKey(IncidentSource.TORONTO_ROAD, id), id)
                .coordinates(coordinates)
                .category(category)
                .reportedAt(NOW)
                .build();
    }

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