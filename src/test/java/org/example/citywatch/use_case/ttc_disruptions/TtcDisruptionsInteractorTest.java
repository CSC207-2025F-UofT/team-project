package org.example.citywatch.use_case.ttc_disruptions;

import org.example.citywatch.entity.EffectivePeriod;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.TransitScope;
import org.example.citywatch.entity.TransitSubscription;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.test_support.InMemoryIncidentCache;
import org.example.citywatch.test_support.InMemoryProfileRepository;
import org.example.citywatch.use_case.gateway.DataAccessException;
import org.example.citywatch.use_case.gateway.IncidentSnapshot;
import org.example.citywatch.use_case.gateway.ProfileRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for TtcDisruptionsInteractor.
 */
class TtcDisruptionsInteractorTest {

    private static final Instant FETCHED = Instant.parse("2026-12-02T12:00:00Z");

    private static final TransitSubscription LINE_1 = new TransitSubscription(
            TransitSubscription.Type.ROUTE, "1", "Line 1 (Yonge-University)", Set.of()
    );

    private final InMemoryIncidentCache cache = new InMemoryIncidentCache();
    private final InMemoryProfileRepository profiles = new InMemoryProfileRepository();
    private final RecordingOutput output = new RecordingOutput();

    /**
     * Matches alerts and general advisories from the saved snapshot reach the presenter as rows.
     */
    @Test
    void testLoadShowsMatchesAndAdvisories() throws DataAccessException {
        Incident lineOne = Incident.builder(key("81228"), "Line 1: track work")
                .transitScopes(List.of(scope("1", "13820")))
                .effectivePeriods(List.of(new EffectivePeriod(Optional.of(FETCHED), Optional.empty())))
                .build();
        Incident general = Incident.builder(key("600"), "Holiday service")
                .transitScopes(List.of(scope(null, null)))
                .build();
        Incident otherRoute = Incident.builder(key("104"), "110: detour")
                .transitScopes(List.of(scope("110", null)))
                .build();
        cache.commit(new IncidentSnapshot(IncidentSource.TTC, FETCHED,
                List.of(lineOne, general, otherRoute)), List.of());
        profiles.save(UserProfile.empty("local").withTransitSubscriptions(Set.of(LINE_1)));

        interactor().load();

        TtcDisruptionsOutputData data = output.data;
        assertEquals(Optional.of(FETCHED), data.retrievedAt);
        assertTrue(data.hasSubscriptions);

        // Only the Line 1 alert is a match
        assertEquals(1, data.matches.size());
        assertEquals("81228", data.matches.get(0).alertId);
        assertEquals(List.of("Line 1 (Yonge-University)"), data.matches.get(0).affectedNames);

        // The time is passed unchanged
        assertEquals(Optional.of(FETCHED), data.matches.get(0).periods.get(0).start);
        assertEquals(Optional.empty(), data.matches.get(0).periods.get(0).end);

        // The general advisory is kept apart from matches
        assertEquals(1, data.generalAdvisories.size());
        assertEquals("600", data.generalAdvisories.get(0).alertId);
    }

    /**
     * Before the first successful TTC fetch, the screen gets an empty result, not an error.
     */
    @Test
    void testLoadWithNoSnapshotYet() throws DataAccessException {
        profiles.save(UserProfile.empty("local").withTransitSubscriptions(Set.of(LINE_1)));

        interactor().load();

        assertNull(output.error);
        assertFalse(output.data.retrievedAt.isPresent());
        assertTrue(output.data.matches.isEmpty());
        assertTrue(output.data.generalAdvisories.isEmpty());
    }

    /**
     * With no saved profile, nothing matches, but general advisories are still shown.
     */
    @Test
    void testLoadWithNoSubscriptions() throws DataAccessException {
        Incident general = Incident.builder(key("600"), "Holiday service")
                .transitScopes(List.of(scope(null, null)))
                .build();
        cache.commit(new IncidentSnapshot(IncidentSource.TTC, FETCHED, List.of(general)), List.of());

        interactor().load();

        assertFalse(output.data.hasSubscriptions);
        assertTrue(output.data.matches.isEmpty());
        assertEquals(1, output.data.generalAdvisories.size());
    }

    /**
     * If the profile reading fails, the presenter gets an error message (not the data).
     */
    @Test
    void testLoadProfileReadFails() {
        ProfileRepository broken = new ProfileRepository() {
            @Override
            public Optional<UserProfile> load() throws DataAccessException {
                throw new DataAccessException("Could not read profile.");
            }

            @Override
            public void save(UserProfile profile) {
            }
        };

        new TtcDisruptionsInteractor(cache, broken, new TtcAlertMatcher(), output).load();

        assertEquals("Could not read profile.", output.error);
        assertNull(output.data);
    }

    private TtcDisruptionsInteractor interactor() {
        return new TtcDisruptionsInteractor(cache, profiles, new TtcAlertMatcher(), output);
    }

    private static IncidentKey key(String id) {
        return new IncidentKey(IncidentSource.TTC, id);
    }

    private static TransitScope scope(String routeId, String stopId) {
        return new TransitScope(Optional.ofNullable(routeId), Optional.ofNullable(stopId));
    }

    /** Fake presenter that remembers what it was given, so the test can check it. */
    private static final class RecordingOutput implements TtcDisruptionsOutputBoundary {
        private TtcDisruptionsOutputData data;
        private String error;

        @Override
        public void presentDisruptions(TtcDisruptionsOutputData data) {
            this.data = data;
        }

        @Override
        public void presentError(String message) {
            this.error = message;
        }
    }
}
