package data_access;

import entity.Trip;
import use_case.trip_management.TripGateway;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryTripDataAccessObject implements TripGateway {

    private final Map<String, Trip> trips = new HashMap<>();

    @Override
    public void save(Trip trip) {
        trips.put(trip.getTripId(), trip);
    }

    @Override
    public Trip findById(String tripId) {
        return trips.get(tripId);
    }

    @Override
    public List<Trip> findByUserId(String userId) {
        List<Trip> result = new ArrayList<>();

        for (Trip trip : trips.values()) {
            if (trip.getUserId().equals(userId)) {
                result.add(trip);
            }
        }

        return result;
    }

    @Override
    public void delete(String tripId) {
        trips.remove(tripId);
    }
}
