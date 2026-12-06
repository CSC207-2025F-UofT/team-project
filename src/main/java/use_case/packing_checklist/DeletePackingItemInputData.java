package use_case.packing_checklist;

public class DeletePackingItemInputData {

    private final String userId;
    private final String itemId;

    public DeletePackingItemInputData(
            String userId, String itemId) {
        this.userId = userId;
        this.itemId = itemId;
    }

    public String getUserId() {
        return userId;
    }

    public String getItemId() {
        return itemId;
    }
}
