package use_case.delete_item;

public class DeleteItemInputData {
    private final String itemId;

    public DeleteItemInputData(String itemId) {
        this.itemId = itemId;
    }

    public String getItemId() {
        return itemId;
    }
}
