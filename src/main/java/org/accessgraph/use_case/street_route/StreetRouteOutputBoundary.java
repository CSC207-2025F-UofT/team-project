package org.accessgraph.use_case.street_route;

public interface StreetRouteOutputBoundary {
    /** A route is being looked for, which takes a moment because it is asked of a service on the network. */
    void prepareWaitingView(TravelMode mode);

    void prepareSuccessView(StreetRouteOutputData outputData);

    void prepareFailView(String errorMessage);
}
