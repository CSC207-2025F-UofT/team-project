package use_case.trip_management;

public class DeleteTripInputData {

    private final String tripId;
    private final String userId;

    public DeleteTripInputData(String tripId, String userId) {
        this.tripId = tripId;
        this.userId = userId;
    }

    public String getTripId() {
        return tripId;
    }

    public String getUserId() {
        return userId;
    }
}
