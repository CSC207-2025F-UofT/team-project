package org.example.citywatch.use_case.road_dashboard;

import org.example.citywatch.entity.Coordinates;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.SavedLocation;
import org.junit.jupiter.api.Test;
import org.example.citywatch.entity.UserPreferences;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.test_support.InMemoryIncidentCache;
import org.example.citywatch.test_support.InMemoryProfileRepository;
import org.example.citywatch.use_case.gateway.IncidentSnapshot;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NearbyRoadRestrictionFilterTest {
    // Fix the time so the reports age is same every time the tests are run.
    private static final Instant NOW = Instant.parse("2026-11-29T12:00:00Z");
    private static final Coordinates CAMPUS = new Coordinates(43.6600, -79.3957);

    // Inmemory versions let the test supply their own snapshots and profile
    private final InMemoryIncidentCache cache = new InMemoryIncidentCache();
    private final InMemoryProfileRepository profiles = new InMemoryProfileRepository();
    private final NearbyRoadRestrictionFilter filter =
            new NearbyRoadRestrictionFilter(cache, profiles);
    @Test
    void keepsReportsInsideAndOnTheRadius() {
        Coordinates campus = new Coordinates(43.6600, -79.3957);
        Coordinates boundary = new Coordinates(43.6645, -79.3957);
        double radius = NearbyRoadRestrictionFilter.distanceMetres(campus, boundary);
        SavedLocation location = new SavedLocation("campus", "Campus", campus, radius);

        Incident inside = road("inside", new Coordinates(43.6620, -79.3957));
        Incident onBoundary = road("boundary", boundary);
        Incident outside = road("outside", new Coordinates(43.6670, -79.3957));

        var matches = filter.filterByDistance(List.of(inside, onBoundary, outside), List.of(location));

        assertEquals(2, matches.size());
        assertEquals(inside.getKey(), matches.get(0).getIncident().getKey());
        assertEquals(onBoundary.getKey(), matches.get(1).getIncident().getKey());
        assertEquals("campus", matches.get(1).getMatchedLocation().getId());
        assertEquals(radius, matches.get(1).getDistanceMetres());
    }

    @Test
    void excludesReportsJustOutsideAFixedRadius() {
        SavedLocation campus = new SavedLocation("campus", "Campus", CAMPUS, 500);

        // Along the same meridian, distance is Earth's radius times the latitude gap in radians.
        // These reports are about 499.27 m and 500.38 m from campus.
        Incident inside = road("inside", new Coordinates(43.66449, -79.3957));
        Incident outside = road("outside", new Coordinates(43.66450, -79.3957));

        var matches = filter.filterByDistance(List.of(inside, outside), List.of(campus));

        assertEquals(List.of("inside"), reportIds(matches));
        assertEquals(499.27, matches.get(0).getDistanceMetres(), 0.01);
    }

    private static Incident road(String id, Coordinates coordinates) {
        return Incident.builder(new IncidentKey(IncidentSource.TORONTO_ROAD, id), id)
                .coordinates(coordinates)
                .build();
    }

    @Test
    void usesLatestSnapshotAndAppliesTheSelectedLocationAndCategory() throws Exception {
        Coordinates station = new Coordinates(43.6700, -79.3957);
        profiles.save(UserProfile.empty("user").withSavedLocations(List.of(
                new SavedLocation("campus", "Campus", CAMPUS, 500),
                new SavedLocation("station", "Station", station, 500))));

        // Older report must disappear from the results after the next snapshot
        cache.commit(new IncidentSnapshot(IncidentSource.TORONTO_ROAD, NOW.minusSeconds(60),
                List.of(report("old-snapshot", "CONSTRUCTION", CAMPUS).build())), List.of());

        // Hazard has right location. The station work has the right type.
        // Only CAMPUS WORK satisfies both selections
        cache.commit(new IncidentSnapshot(IncidentSource.TORONTO_ROAD, NOW, List.of(
                report("campus-work", "CONSTRUCTION", CAMPUS).build(),
                report("campus-hazard", "HAZARD", CAMPUS).build(),
                report("station-work", "CONSTRUCTION", station).build())), List.of());

        assertEquals(List.of("campus-work"), reportIds(
                filter.findMatches(Optional.of("campus"), Optional.of("CONSTRUCTION"), NOW)));
    }

    @Test
    void appliesSavedCategoriesAndRecencyIncludingUnknownTimestamps() throws Exception {
        UserProfile profile = UserProfile.empty("user").withSavedLocations(List.of(
                new SavedLocation("campus", "Campus", CAMPUS, 500)));
        var weights = profile.getPreferences().getRankingWeights();
        var maximumAge = Optional.of(Duration.ofDays(1));
        var categories = Set.of("CONSTRUCTION");

        // All reports are at campus, so distance plays no role in this test
        // Each report checks a different category or timestamp case
        cache.commit(new IncidentSnapshot(IncidentSource.TORONTO_ROAD, NOW, List.of(
                report("updated", "CONSTRUCTION", CAMPUS)
                        .reportedAt(NOW.minus(Duration.ofDays(2)))
                        .sourceUpdatedAt(NOW.minus(Duration.ofHours(2))).build(),
                report("expired", "CONSTRUCTION", CAMPUS)
                        .reportedAt(NOW.minus(Duration.ofDays(2))).build(),
                report("unknown", "CONSTRUCTION", CAMPUS).build(),
                report("hazard", "HAZARD", CAMPUS)
                        .reportedAt(NOW.minus(Duration.ofHours(1))).build())), List.of());

        profiles.save(profile.withPreferences(new UserPreferences(
                categories, maximumAge, false, weights)));
        assertEquals(List.of("updated"), reportIds(
                filter.findMatches(Optional.empty(), Optional.empty(), NOW)));

        profiles.save(profile.withPreferences(new UserPreferences(
                categories, maximumAge, true, weights)));
        assertEquals(List.of("updated", "unknown"), reportIds(
                filter.findMatches(Optional.empty(), Optional.empty(), NOW)));
    }

    @Test
    void keepsOneClosestLocationAndSkipsReportsWithoutCoordinates() {
        // All 3 Locations qualify for the first report. The near two locations have identical coordinates,
        // so their ids decide the tie
        SavedLocation farther = new SavedLocation("farther", "Farther",
                new Coordinates(43.6620, -79.3957), 500);
        SavedLocation nearZ = new SavedLocation("near-z", "Near Z", CAMPUS, 500);
        SavedLocation nearA = new SavedLocation("near-a", "Near A", CAMPUS, 500);
        Incident withCoordinates = report("with-coordinates", "CONSTRUCTION", CAMPUS).build();
        Incident withoutCoordinates = Incident.builder(
                new IncidentKey(IncidentSource.TORONTO_ROAD, "no-coordinates"), "No coordinates").build();

        var matches = filter.filterByDistance(
                List.of(withCoordinates, withoutCoordinates), List.of(farther, nearZ, nearA));

        assertEquals(List.of("with-coordinates"), reportIds(matches));
        assertEquals("near-a", matches.get(0).getMatchedLocation().getId());
    }

    // Compare report IDs so each assertion shows exactly which restriction matched
    private static List<String> reportIds(List<NearbyRoadRestrictionMatch> matches) {
        return matches.stream()
                .map(match -> match.getIncident().getKey().getSourceRecordId())
                .collect(Collectors.toList());
    }
    // Return the builder so each test can add timestamps or leave them absent
    private static Incident.Builder report(String id, String category, Coordinates coordinates) {
        return Incident.builder(new IncidentKey(IncidentSource.TORONTO_ROAD, id), id)
                .category(category)
                .coordinates(coordinates);
    }

}