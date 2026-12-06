package use_case.activity_scheduling;

public class CreateActivityOutputData {

    private final String activityId;
    private final String tripId;
    private final String name;

    public CreateActivityOutputData(
            String activityId,
            String tripId,
            String name) {

        this.activityId = activityId;
        this.tripId = tripId;
        this.name = name;
    }

    public String getActivityId() {
        return activityId;
    }

    public String getTripId() {
        return tripId;
    }

    public String getName() {
        return name;
    }
}
