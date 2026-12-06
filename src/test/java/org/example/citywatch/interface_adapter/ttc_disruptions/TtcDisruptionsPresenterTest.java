package org.example.citywatch.interface_adapter.ttc_disruptions;

import org.example.citywatch.entity.EffectivePeriod;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.TransitScope;
import org.example.citywatch.entity.TransitSubscription;
import org.example.citywatch.interface_adapter.ttc_disruptions.TtcDisruptionsViewModel.AlertItem;
import org.example.citywatch.use_case.ttc_disruptions.TtcAlertMatcher;
import org.example.citywatch.use_case.ttc_disruptions.TtcDisruptionsOutputData;
import org.example.citywatch.use_case.ttc_disruptions.TtcDisruptionsOutputData.PeriodRow;
import org.example.citywatch.use_case.ttc_disruptions.TtcDisruptionsOutputData.AlertRow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for TtcDisruptionsPresenter. Times use UTC so the expected text is the same on every computer.
 */
class TtcDisruptionsPresenterTest {
    private static final Instant FETCHED = Instant.parse("2026-12-03T15:30:00Z");
    private static final String FETCHED_TEXT = "3 Dec 2026, 3:30 PM";
    private static final Instant END = Instant.parse("2026-12-05T10:00:00Z");
    private static final String END_TEXT = "5 Dec 2026, 10:00 AM";

    private static final TransitSubscription LINE_1 = new TransitSubscription(
            TransitSubscription.Type.ROUTE, "1", "Line 1 (Yonge-University)", Set.of());

    private TtcDisruptionsViewModel viewModel;
    private TtcDisruptionsPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new TtcDisruptionsViewModel();
        presenter = new TtcDisruptionsPresenter(viewModel, ZoneOffset.UTC);
    }

    /** A matched alert shows its subscriptions in the label, and every detail as text. */
    @Test
    void testPresentMatchedAlert() throws Exception {
        Incident alert = Incident.builder(key("81228"), "Line 1: track work")
                .description("Shuttle buses run between Bloor-Yonge and Osgoode.")
                .sourceUrl("https://www.ttc.ca/service-advisories")
                .transitScopes(List.of(scope("1", "13820")))
                .effectivePeriods(List.of(new EffectivePeriod(Optional.of(FETCHED), Optional.of(END))))
                .build();

        present(Optional.of(FETCHED), Set.of(LINE_1), alert);

        AlertItem item = viewModel.getMatches().get(0);
        assertEquals("81228", item.alertId);
        assertEquals("Line 1 (Yonge-University) - track work", item.label);
        assertEquals("track work", item.title);
        assertEquals("Shuttle buses run between Bloor-Yonge and Osgoode.", item.description);
        assertEquals("Affects: Line 1 (Yonge-University)", item.affectedText);
        assertEquals("From " + FETCHED_TEXT + " until " + END_TEXT, item.timeText);
        assertEquals("https://www.ttc.ca/service-advisories", item.sourceUrl);
        assertEquals("Last updated: " + FETCHED_TEXT, viewModel.getStatusText());
        assertEquals("", viewModel.getEmptyText());
    }

    /** A general advisory gets its own label, and missing optional fields become empty text. */
    @Test
    void testPresentGeneralAdvisory() throws Exception {
        Incident general = Incident.builder(key("600"), "Holiday service")
                .transitScopes(List.of(scope(null, null)))
                .build();

        present(Optional.of(FETCHED), Set.of(LINE_1), general);

        AlertItem item = viewModel.getAdvisories().get(0);
        assertEquals("General - Holiday service", item.label);
        assertEquals("", item.description);
        assertEquals("", item.affectedText);
        assertEquals(TtcDisruptionsPresenter.NO_TIME, item.timeText);
        assertEquals(TtcDisruptionsPresenter.NO_MATCHES, viewModel.getEmptyText());
    }

    /** The three empty states: no data yet, no subscriptions, and loaded with zero matches. */
    @Test
    void testPresentEmptyStates() throws Exception {
        present(Optional.empty(), Set.of(LINE_1));
        assertEquals(TtcDisruptionsPresenter.NO_DATA_YET, viewModel.getEmptyText());
        assertEquals("", viewModel.getStatusText());

        present(Optional.of(FETCHED), Set.of());
        assertEquals(TtcDisruptionsPresenter.NO_SUBSCRIPTIONS, viewModel.getEmptyText());

        present(Optional.of(FETCHED), Set.of(LINE_1));
        assertEquals(TtcDisruptionsPresenter.NO_MATCHES, viewModel.getEmptyText());
    }

    /** A period with only a start, or only an end, still shows readable text. */
    @Test
    void testPresentOpenEndedPeriods() throws Exception {
        Incident alert = Incident.builder(key("81624"), "Line 1: elevator")
                .transitScopes(List.of(scope("1", null)))
                .effectivePeriods(List.of(
                        new EffectivePeriod(Optional.of(FETCHED), Optional.empty()),
                        new EffectivePeriod(Optional.empty(), Optional.of(END))))
                .build();

        present(Optional.of(FETCHED), Set.of(LINE_1), alert);

        assertEquals("From " + FETCHED_TEXT + " until further notice\nUntil " + END_TEXT,
                viewModel.getMatches().get(0).timeText);
    }

    /** The service name TTC puts in front of the title is removed, because the label already starts with it. */
    @Test
    void testShortTitle() {
        // Subway and accessibility alerts: "<name>: <what happened>"
        assertEquals("There is no subway service",
                TtcDisruptionsPresenter.shortTitle("Line 1 Yonge-University: There is no subway service"));
        // One bus route: "<route> \u2013 <what happened>"
        assertEquals("Route change, due to Ontario Line construction",
                TtcDisruptionsPresenter.shortTitle("88 South Leaside \u2013 Route change, due to Ontario Line construction"));
        // Several routes: TTC leaves the name out, so the title starts with the dash
        assertEquals("Route change due to construction ending",
                TtcDisruptionsPresenter.shortTitle("\u2013 Route change due to construction ending"));
        // No separator: unchanged
        assertEquals("Holiday service", TtcDisruptionsPresenter.shortTitle("Holiday service"));
    }

    /** An error message reaches the view model. */
    @Test
    void testPresentError() throws Exception {
        presenter.presentError("Could not read profile.");
        SwingUtilities.invokeAndWait(() -> { });   // wait for the queued Swing update

        assertEquals("Could not read profile.", viewModel.getError());
    }

    private static IncidentKey key(String id) {
        return new IncidentKey(IncidentSource.TTC, id);
    }

    private static TransitScope scope(String routeId, String stopId) {
        return new TransitScope(Optional.ofNullable(routeId), Optional.ofNullable(stopId));
    }


    // ---------- helpers ----------

    /** Runs the real matcher, builds the output data, and waits for the Swing update. */
    private void present(Optional<Instant> retrievedAt, Set<TransitSubscription> subscriptions,
                         Incident... alerts) throws Exception {
        TtcAlertMatcher.Result result = new TtcAlertMatcher().match(List.of(alerts), subscriptions);
        List<AlertRow> matches = new ArrayList<>();
        for (TtcAlertMatcher.Match match : result.matches) {
            matches.add(row(match.alert, match.affected));
        }
        List<AlertRow> advisories = new ArrayList<>();
        for (Incident alert : result.generalAdvisories) {
            advisories.add(row(alert, Set.of()));
        }
        presenter.presentDisruptions(
                new TtcDisruptionsOutputData(retrievedAt, !subscriptions.isEmpty(), matches, advisories));
        SwingUtilities.invokeAndWait(() -> { });
    }

    /** Builds the row the interactor would send, so these tests only check the presenter. */
    private static AlertRow row(Incident alert, Set<TransitSubscription> affected) {
        List<String> names = new ArrayList<>();
        for (TransitSubscription subscription : affected) {
            names.add(subscription.getDisplayName());
        }
        names.sort(null);
        List<PeriodRow> periods = new ArrayList<>();
        for (EffectivePeriod period : alert.getEffectivePeriods()) {
            periods.add(new PeriodRow(period.getStart(), period.getEnd()));
        }
        return new AlertRow(alert.getKey().getSourceRecordId(), alert.getTitle(), alert.getDescription(),
                names, periods, alert.getSourceUrl());
    }
}
