package use_case.workout_history;

import java.time.LocalDateTime;
import java.util.*;

public final class ActivityTuple {
    public static final String ACTIVITY_TYPE_WORKOUT = "workout";
    public static final String ACTIVITY_TYPE_EXERCISE = "exercise";
    private final Map.Entry<String, LocalDateTime> nameAndDate;
    private final String activityType;

    public ActivityTuple(String activityName, LocalDateTime date, String activityType) {
        Objects.requireNonNull(activityName, "activityName");
        Objects.requireNonNull(date, "date");
        if (!ACTIVITY_TYPE_WORKOUT.equals(activityType) && !ACTIVITY_TYPE_EXERCISE.equals(activityType)) {
            throw new IllegalArgumentException("activityType must be \"" + ACTIVITY_TYPE_WORKOUT
                    + "\" or \"" + ACTIVITY_TYPE_EXERCISE + "\" but was: " + activityType);
        }
        this.nameAndDate = new AbstractMap.SimpleImmutableEntry<>(activityName, date);
        this.activityType = activityType;
    }

    public Map.Entry<String, LocalDateTime> getNameAndDate() { return nameAndDate; }
    public String getActivityName() { return nameAndDate.getKey(); }
    public LocalDateTime getDate() { return nameAndDate.getValue(); }
    public String getActivityType() { return activityType; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ActivityTuple)) {
            return false;
        }
        ActivityTuple that = (ActivityTuple) o;
        return nameAndDate.equals(that.nameAndDate) && activityType.equals(that.activityType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nameAndDate, activityType);
    }

    @Override
    public String toString() {
        return "([" + getActivityName() + ": " + getDate() + "], " + activityType + ')';
    }
}
