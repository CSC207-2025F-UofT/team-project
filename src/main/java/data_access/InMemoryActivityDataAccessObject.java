package data_access;

import entity.Activity;
import use_case.activity_scheduling.ActivityGateway;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryActivityDataAccessObject
        implements ActivityGateway {

    private final Map<String, Activity> activities =
            new HashMap<>();

    @Override
    public void save(Activity activity) {
        if (activity == null) {
            throw new IllegalArgumentException(
                    "Activity cannot be null.");
        }

        activities.put(
                activity.getActivityId(),
                copyOf(activity));
    }

    @Override
    public Activity findById(String activityId) {
        Activity activity = activities.get(activityId);

        return activity == null ? null : copyOf(activity);
    }

    @Override
    public List<Activity> findByTripId(String tripId) {
        List<Activity> result = new ArrayList<>();

        for (Activity activity : activities.values()) {
            if (activity.getTripId().equals(tripId)) {
                result.add(copyOf(activity));
            }
        }

        result.sort(
                Comparator.comparing(Activity::getDate)
                        .thenComparing(Activity::getStartTime)
                        .thenComparing(Activity::getActivityId)
        );

        return result;
    }

    @Override
    public void delete(String activityId) {
        activities.remove(activityId);
    }

    @Override
    public void deleteByTripId(String tripId) {
        activities.values().removeIf(
                activity -> activity.getTripId().equals(tripId));
    }

    private Activity copyOf(Activity activity) {
        return new Activity(
                activity.getActivityId(),
                activity.getTripId(),
                activity.getName(),
                activity.getDate(),
                activity.getStartTime(),
                activity.getEndTime(),
                activity.getLocation(),
                activity.getDescription()
        );
    }
}
