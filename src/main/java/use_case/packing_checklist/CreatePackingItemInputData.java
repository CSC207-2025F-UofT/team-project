package use_case.packing_checklist;

public class CreatePackingItemInputData {

    private final String userId;
    private final String tripId;
    private final String name;
    private final int quantity;

    public CreatePackingItemInputData(
            String userId,
            String tripId,
            String name,
            int quantity) {

        this.userId = userId;
        this.tripId = tripId;
        this.name = name;
        this.quantity = quantity;
    }

    public String getUserId() {
        return userId;
    }

    public String getTripId() {
        return tripId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }
}
