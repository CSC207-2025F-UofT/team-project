package org.example.citywatch.use_case.transit_subscriptions;

import org.example.citywatch.entity.TransitSubscription;

public interface TransitSubscriptionsInputBoundary {
    void load();                                        // View the screen: show the catalog and saved subscriptions
    void add(TransitSubscriptionsInputData input);      // Follow a route or station
    void remove(TransitSubscription input);             // Unfollow a route or station
}
