package use_case.packing_checklist;

public class GetPackingItemsInputData {

    private final String userId;
    private final String tripId;

    public GetPackingItemsInputData(
            String userId, String tripId) {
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
