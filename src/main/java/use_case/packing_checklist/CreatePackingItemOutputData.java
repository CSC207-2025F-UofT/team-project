
package use_case.packing_checklist;

public class CreatePackingItemOutputData {

    private final String itemId;
    private final String tripId;
    private final String name;
    private final int quantity;

    public CreatePackingItemOutputData(
            String itemId,
            String tripId,
            String name,
            int quantity) {

        this.itemId = itemId;
        this.tripId = tripId;
        this.name = name;
        this.quantity = quantity;
    }

    public String getItemId() {
        return itemId;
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
