package org.example.citywatch.use_case.transit_subscriptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.example.citywatch.entity.TransitSubscription;

/**
 * Result of a TTC subscriptions action, passed from the interactor to the presenter.
 */
public final class TransitSubscriptionsOutputData {
    /** Tell what happened, so the presenter can show the right feedback */
    public enum Outcome {
        LOADED,
        ADDED,
        ALREADY_SUBSCRIBED,
        REMOVED
    }

    public final Outcome outcome;
    public final List<ServiceRow> subscriptions;        // routes and stations the user follows
    public final List<ServiceRow> available;            // every route and station in the catalog

    /**
     * @param outcome what happened
     * @param subscriptions the user's subscriptions, sorted by the interactor
     * @param available all services from the TTC catalog
     */
    public TransitSubscriptionsOutputData(
            Outcome outcome, List<TransitSubscription> subscriptions, List<TransitSubscription> available) {
        this.outcome = Objects.requireNonNull(outcome);
        this.subscriptions = toRows(subscriptions);
        this.available = toRows(available);
    }

    // Converts entities into simple rows so outer layers (presenter, view) never touch entity objects
    private static List<ServiceRow> toRows(List<TransitSubscription> services) {
        List<ServiceRow> rows = new ArrayList<>();
        for (TransitSubscription service : services) {
            rows.add(new ServiceRow(service));
        }
        return List.copyOf(rows);
    }

    /** One route or station as shown on screen */
    public static final class ServiceRow {
        public final TransitSubscription.Type type;
        public final String serviceId;
        public final String displayName;

        private ServiceRow(TransitSubscription service) {
            type = service.getType();
            serviceId = service.getServiceId();
            displayName = service.getDisplayName();
        }
    }
}