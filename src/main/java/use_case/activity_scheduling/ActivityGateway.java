package use_case.activity_scheduling;

import entity.Activity;
import java.util.List;

public interface ActivityGateway {

    // Create or update an activity.
    void save(Activity activity);

    // Find one activity by its ID.
    Activity findById(String activityId);

    // Find all activities belonging to a trip.
    List<Activity> findByTripId(String tripId);

    // Delete one activity.
    void delete(String activityId);

    // Delete all activities belonging to a trip.
    void deleteByTripId(String tripId);
}
