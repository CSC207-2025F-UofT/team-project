package use_case.trip_management;

import entity.Trip;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GetTripsOutputData {

    private final List<Trip> trips;

    public GetTripsOutputData(List<Trip> trips) {
        this.trips = Collections.unmodifiableList(
                new ArrayList<>(trips));
    }

    public List<Trip> getTrips() {
        return trips;
    }
}
