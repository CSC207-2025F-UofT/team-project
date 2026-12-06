package use_case.activity_recommendation;

public class GetRecommendationsInputData {

    private final String userId;
    private final String tripId;

    public GetRecommendationsInputData(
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
