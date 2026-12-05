package org.example.citywatch.use_case.ttc_disruptions;

import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.TransitScope;
import org.example.citywatch.entity.TransitSubscription;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.Line;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TtcAlertMatcherTest {
    // ---------- sample subscriptions ----------
    private static final TransitSubscription LINE_1 = new TransitSubscription(
            TransitSubscription.Type.ROUTE, "1", "Line 1 (Yonge-University)", Set.of()
    );
    private static final TransitSubscription LESLIE = new TransitSubscription(
            TransitSubscription.Type.STATION, "Leslie Station", "Leslie Station", Set.of("13848", "13847")
    );

    private final TtcAlertMatcher matcher = new TtcAlertMatcher();

    // ---------- helpers ----------
    private static TransitScope scope(String routeId, String stopId) {
        return new TransitScope(Optional.ofNullable(routeId), Optional.ofNullable(stopId));
    }

    private static Incident alert(String id, TransitScope... scopes) {
        return Incident.builder(new IncidentKey(IncidentSource.TTC, id), "Alert " + id)
                .transitScopes(List.of(scopes))
                .build();
    }

    // ---------- tests ----------

    @Test
    void testMatchRouteAlert() {
        Incident alert = alert("81228", scope("1", "13820"), scope("1", "13821"));

        TtcAlertMatcher.Result result = matcher.match(List.of(alert), Set.of(LINE_1));

        assertEquals(1, result.matches.size());
        assertEquals(alert, result.matches.get(0).alert);
        assertEquals(Set.of(LINE_1), result.matches.get(0).affected);
        assertTrue(result.generalAdvisories.isEmpty());
    }

    @Test
    void testMatchStationAlert() {
        // From actual alert data:
        //      alert id 81624: "Leslie: Escalator 59P1E out of service ..."
        //      informed_entity: "13848" the Leslie station
        Incident alert = alert("81624", scope(null, "13848"));

        TtcAlertMatcher.Result result = matcher.match(List.of(alert), Set.of(LINE_1, LESLIE));

        assertEquals(1, result.matches.size());
        assertEquals(Set.of(LESLIE), result.matches.get(0).affected);
    }

    @Test
    void testMatchNoSubscriptionAffected() {
        Incident alert = alert("104", scope("110", null));

        TtcAlertMatcher.Result result = matcher.match(List.of(alert), Set.of(LINE_1, LESLIE));

        assertTrue(result.matches.isEmpty());
        assertTrue(result.generalAdvisories.isEmpty());
    }

    @Test
    void testMatchAlertAffectingTwoSubscriptions() {
        // alert of id 500 is a made-up alert (not in the real feed):
        //      scopes 1 and 3 both relates to Line 1, scope 2 to Leslie.
        Incident alert = alert("500", scope("1", "13820"), scope(null, "13848"), scope("1", null));

        TtcAlertMatcher.Result result = matcher.match(List.of(alert), Set.of(LINE_1, LESLIE));

        assertEquals(1, result.matches.size());
        assertEquals(Set.of(LINE_1, LESLIE), result.matches.get(0).affected);
    }

    @Test
    void testMatchGeneralAdvisoryKeptSeparate() {
        // The actual feed didn't have general alerts, so the general advisories are made up.
        Incident general = alert("600", scope(null, null));
        Incident lineOne = alert("601", scope("1", null));

        TtcAlertMatcher.Result result = matcher.match(List.of(general, lineOne), Set.of(LINE_1));

        assertEquals(List.of(general), result.generalAdvisories);
        assertEquals(lineOne, result.matches.get(0).alert);
    }

    /** affects: Route subscriptions check only the route id, and station subscriptions check only the stop id. */
    @Test
    void testAffectsRouteIgnoresStop() {
        assertTrue(TtcAlertMatcher.affects(scope("1", "13820"), LINE_1));
        assertTrue(TtcAlertMatcher.affects(scope("1", null), LINE_1));
        assertFalse(TtcAlertMatcher.affects(scope(null, "13848"), LINE_1));
        assertTrue(TtcAlertMatcher.affects(scope(null, "13848"), LESLIE));
        assertFalse(TtcAlertMatcher.affects(scope("1", "13820"), LESLIE));
    }

    @Test
    void testMatchSkipsNoEffectAlert() {
        // From actual alert data: alert id 00005 is a rider survey with effect NO_EFFECT
        TransitSubscription line5 = new TransitSubscription(
                TransitSubscription.Type.ROUTE, "5", "Line 5 (Eglinton)", Set.of());
        Incident survey = Incident.builder(new IncidentKey(IncidentSource.TTC, "00005"),
                        "Tell us about your experience riding on Line 5.")
                .category("NO_EFFECT")
                .transitScopes(List.of(scope("5", null)))
                .build();

        TtcAlertMatcher.Result result = matcher.match(List.of(survey), Set.of(line5));

        assertTrue(result.matches.isEmpty());
        assertTrue(result.generalAdvisories.isEmpty());
    }
}
