package org.example.citywatch.use_case.ttc_disruptions;

import org.example.citywatch.entity.EffectivePeriod;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.TransitSubscription;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Result of loading TTC disruptions.
 */
public final class TtcDisruptionsOutputData {

    public final Optional<Instant> retrievedAt;     // when the alerts were fetched
    public final boolean hasSubscriptions;
    public final List<AlertRow> matches;
    public final List<AlertRow> generalAdvisories;

    /**
     * @param retrievedAt when the TTC snapshot was fetched, or empty if there is none
     * @param hasSubscriptions whether the user follows any route or station
     * @param result the matcher result
     */
    public TtcDisruptionsOutputData(Optional<Instant> retrievedAt, boolean hasSubscriptions, TtcAlertMatcher.Result result) {
        this.retrievedAt = retrievedAt;
        this.hasSubscriptions = hasSubscriptions;

        List<AlertRow> matchRows = new ArrayList<>();
        for (TtcAlertMatcher.Match match : result.matches) {
            matchRows.add(new AlertRow(match.alert, match.affected));
        }
        this.matches = List.copyOf(matchRows);

        List<AlertRow> advisoryRows = new ArrayList<>();
        for (Incident alert : result.generalAdvisories) {
            advisoryRows.add(new AlertRow(alert, List.of()));
        }
        this.generalAdvisories = List.copyOf(advisoryRows);
    }

    /**
     * An alert as simple values.
     */
    public static final class AlertRow {
        public final String alertId;
        public final String title;
        public final Optional<String> description;
        public final List<String> affectedNames;    // Display names of the affected subscriptions
        public final List<PeriodRow> periods;
        public final Optional<String> sourceUrl;

        AlertRow(Incident alert, Iterable<TransitSubscription> affectedSubscriptions) {
            this.alertId = alert.getKey().getSourceRecordId();
            this.title = alert.getTitle();
            this.description = alert.getDescription();
            this.sourceUrl = alert.getSourceUrl();

            List<String> names = new ArrayList<>();
            for (TransitSubscription subscription : affectedSubscriptions) {
                names.add(subscription.getDisplayName());
            }
            names.sort(null);
            this.affectedNames = List.copyOf(names);

            List<PeriodRow> periodRows = new ArrayList<>();
            for (EffectivePeriod period : alert.getEffectivePeriods()) {
                periodRows.add(new PeriodRow(period.getStart(), period.getEnd()));
            }
            this.periods = List.copyOf(periodRows);
        }
    }

    /**
     * One affective period of an alert.
     */
    public static final class PeriodRow {
        public final Optional<Instant> start;
        public final Optional<Instant> end;

        PeriodRow(Optional<Instant> start, Optional<Instant> end) {
            this.start = start;
            this.end = end;
        }
    }
}
