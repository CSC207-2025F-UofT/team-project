package use_case.activity_scheduling;

public class DeleteActivityInputData {

    private final String userId;
    private final String activityId;

    public DeleteActivityInputData(
            String userId, String activityId) {

        this.userId = userId;
        this.activityId = activityId;
    }

    public String getUserId() {
        return userId;
    }

    public String getActivityId() {
        return activityId;
    }
}
