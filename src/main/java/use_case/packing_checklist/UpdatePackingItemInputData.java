package use_case.packing_checklist;

public class UpdatePackingItemInputData {

    private final String userId;
    private final String itemId;
    private final String name;
    private final int quantity;

    public UpdatePackingItemInputData(
            String userId,
            String itemId,
            String name,
            int quantity) {

        this.userId = userId;
        this.itemId = itemId;
        this.name = name;
        this.quantity = quantity;
    }

    public String getUserId() {
        return userId;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }
}
