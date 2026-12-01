package org.example.citywatch.use_case.transit_subscriptions;

import org.example.citywatch.entity.TransitSubscription;

public final class TransitSubscriptionsInputData {
    public final TransitSubscription.Type type;    // ROUTE or STATION
    public final String serviceId;                 // e.g., "1" or "Finch West Station"

    public TransitSubscriptionsInputData(TransitSubscription.Type type, String serviceId) {
        this.type = type;
        this.serviceId = serviceId;
    }
}
