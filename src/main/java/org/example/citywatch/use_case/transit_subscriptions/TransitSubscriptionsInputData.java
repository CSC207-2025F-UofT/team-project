package org.example.citywatch.use_case.transit_subscriptions;

import org.example.citywatch.entity.TransitSubscription;

public final class TransitSubscriptionsInputData {
    private final TransitSubscription.Type type;    // ROUTE or STATION
    private final String serviceId;                 // e.g., "1" or "Finch West Station"

    public TransitSubscriptionsInputData(TransitSubscription.Type type, String serviceId) {
        this.type = type;
        this.serviceId = serviceId;
    }
}
