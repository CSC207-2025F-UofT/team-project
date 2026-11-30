package org.example.citywatch.use_case.road_dashboard;

import org.example.citywatch.entity.Coordinates;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.RankingPreset;
import org.example.citywatch.entity.RankingWeights;
import org.example.citywatch.entity.SavedLocation;
import org.example.citywatch.entity.UserPreferences;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoadRestrictionRankerTest {
    private static final Instant NOW = Instant.parse("2026-11-30T12:00:00Z");
    private static final double DELTA = 1e-9;
    private static final SavedLocation CAMPUS =
            new SavedLocation("campus", "Campus", new Coordinates(43.6600, -79.3957), 500.0);

    private final RoadRestrictionRanker ranker = new RoadRestrictionRanker();

    @Test
    void closerReportRanksFirstWhenOtherFactorsAreEqual() {
        var farther = match(report("farther").reportedAt(NOW).build(), 350.0);
        var closer = match(report("closer").reportedAt(NOW).build(), 100.0);

        var ranked = ranker.rank(List.of(farther, closer), UserPreferences.defaults(), NOW);

        assertEquals(List.of("closer", "farther"), ids(ranked));
        assertEquals(500.0 / 600.0, ranked.get(0).getProximityScore(), DELTA);
        assertEquals("campus", ranked.get(0).getMatch().getMatchedLocation().getId());
        assertEquals(100.0, ranked.get(0).getMatch().getDistanceMetres(), DELTA);
    }

    @Test
    void recentUpdateRanksAboveOlderReportedTimeAtTheSameDistance() {
        Instant twoDaysAgo = NOW.minus(Duration.ofDays(2));
        var old = match(report("old").reportedAt(twoDaysAgo).build(), 100.0);
        var updated = match(report("updated").reportedAt(twoDaysAgo)
                .sourceUpdatedAt(NOW.minus(Duration.ofHours(1))).build(), 100.0);

        var ranked = ranker.rank(List.of(old, updated), UserPreferences.defaults(), NOW);

        assertEquals(List.of("updated", "old"), ids(ranked));
        assertEquals(1.0 - 1.0 / 168.0, ranked.get(0).getRecencyScore(), DELTA);
        assertEquals(5.0 / 7.0, ranked.get(1).getRecencyScore(), DELTA);
    }

    @Test
    void changingPresetFlipsTheOrderForACloserAndANewerReport() {
        var closer = match(report("closer")
                .reportedAt(NOW.minus(Duration.ofDays(5))).build(), 100.0);
        var newer = match(report("newer")
                .reportedAt(NOW.minus(Duration.ofHours(1))).build(), 350.0);
        var matches = List.of(closer, newer);

        // The input reports stay fixed so the weights account for the order change.
        var nearbyFirst = preferences(Set.of(), RankingPreset.NEARBY_FIRST.getWeights());
        var recentFirst = preferences(Set.of(), RankingPreset.RECENT_FIRST.getWeights());

        assertEquals(List.of("closer", "newer"), ids(ranker.rank(matches, nearbyFirst, NOW)));
        assertEquals(List.of("newer", "closer"), ids(ranker.rank(matches, recentFirst, NOW)));
    }

    @Test
    void unknownSeverityEarnsZeroPointsAndStaysUnknown() {
        var missing = match(report("missing").build(), 100.0);
        var none = match(report("none").severity("None").build(), 100.0);
        var unrecognized = match(report("unrecognized").severity("Unclassified").build(), 100.0);
        var high = match(report("high").severity("High").build(), 100.0);

        var ranked = ranker.rank(
                List.of(unrecognized, none, missing, high), UserPreferences.defaults(), NOW);

        assertEquals(List.of("high", "missing", "none", "unrecognized"), ids(ranked));
        assertEquals(1.0, ranked.get(0).getSeverityScore().orElseThrow(), DELTA);
        assertTrue(ranked.get(1).getSeverityScore().isEmpty());
        assertEquals(0.0, ranked.get(2).getSeverityScore().orElseThrow(), DELTA);
        assertTrue(ranked.get(3).getSeverityScore().isEmpty());
        assertEquals(ranked.get(1).getTotalScore(), ranked.get(2).getTotalScore(), DELTA);
    }

    @Test
    void tiedScoresUseReportIdsInStableOrder() {
        var a = match(report("a").build(), 100.0);
        var b = match(report("b").build(), 100.0);
        var preferences = UserPreferences.defaults();

        assertEquals(List.of("a", "b"), ids(ranker.rank(List.of(b, a), preferences, NOW)));
        assertEquals(List.of("a", "b"), ids(ranker.rank(List.of(a, b), preferences, NOW)));
    }

    @Test
    void onlyExplicitlyPreferredCategoriesEarnCategoryPoints() {
        var hazard = match(report("a-hazard").category("HAZARD").build(), 100.0);
        var construction = match(report("b-construction").category("CONSTRUCTION").build(), 100.0);
        var matches = List.of(hazard, construction);
        var defaults = UserPreferences.defaults();
        var preferred = preferences(Set.of("CONSTRUCTION"), defaults.getRankingWeights());

        var ranked = ranker.rank(matches, preferred, NOW);

        assertEquals(List.of("b-construction", "a-hazard"), ids(ranked));
        assertEquals(1.0, ranked.get(0).getCategoryScore(), DELTA);
        assertEquals(0.0, ranked.get(1).getCategoryScore(), DELTA);
        assertEquals(List.of("a-hazard", "b-construction"), ids(ranker.rank(matches, defaults, NOW)));
    }

    @Test
    void normalizesCustomWeightsAndGivesMissingTimeZeroRecency() {
        var known = match(report("known").reportedAt(NOW).build(), 500.0);
        var unknown = match(report("unknown").build(), 500.0);
        var custom = preferences(Set.of(), new RankingWeights(2.0, 3.0, 0.0, 0.0));

        var ranked = ranker.rank(List.of(unknown, known), custom, NOW);

        assertEquals(List.of("known", "unknown"), ids(ranked));
        // At 500 m, proximity is 0.5. A report from NOW earns 1.0 for recency.
        assertEquals(0.8, ranked.get(0).getTotalScore(), DELTA);
        assertEquals(0.0, ranked.get(1).getRecencyScore(), DELTA);
        assertEquals(0.2, ranked.get(1).getTotalScore(), DELTA);
    }

    private static Incident.Builder report(String id) {
        return Incident.builder(new IncidentKey(IncidentSource.TORONTO_ROAD, id), id);
    }

    private static NearbyRoadRestrictionMatch match(Incident incident, double distance) {
        return new NearbyRoadRestrictionMatch(incident, CAMPUS, distance);
    }

    private static UserPreferences preferences(Set<String> categories, RankingWeights weights) {
        return new UserPreferences(categories, Optional.empty(), true, weights);
    }

    private static List<String> ids(List<RankedRoadRestriction> ranked) {
        return ranked.stream()
                .map(result -> result.getMatch().getIncident().getKey().getSourceRecordId())
                .collect(Collectors.toList());
    }
}