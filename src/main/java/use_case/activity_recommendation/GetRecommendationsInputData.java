package use_case.activity_recommendation;

public class GetRecommendationsInputData {

    private final String userId;
    private final String tripId;
    private final String searchTerm;

    public GetRecommendationsInputData(
            String userId, String tripId) {
        this(userId, tripId, "popular attractions");
    }

    public GetRecommendationsInputData(
            String userId,
            String tripId,
            String searchTerm) {

        this.userId = userId;
        this.tripId = tripId;
        this.searchTerm = searchTerm;
    }

    public String getUserId() {
        return userId;
    }

    public String getTripId() {
        return tripId;
    }

    public String getSearchTerm() {
        return searchTerm;
    }
}
