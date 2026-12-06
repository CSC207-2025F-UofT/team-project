package use_case.activity_scheduling;

public class GetActivitiesInputData {

    private final String userId;
    private final String tripId;

    public GetActivitiesInputData(
            String userId,
            String tripId) {

        this.userId = userId;
        this.tripId = tripId;
    }

    public String getUserId() {
        return userId;
    }

    public String getTripId() {
        return tripId;
    }
}
