package use_case.trip_management;

import entity.Trip;
import java.util.List;

public interface TripGateway {

    void save(Trip trip);

    Trip findById(String tripId);

    List<Trip> findByUserId(String userId);

    void delete(String tripId);
}

