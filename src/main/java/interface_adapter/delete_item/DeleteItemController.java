package interface_adapter.delete_item;

import use_case.delete_item.DeleteItemInputBoundary;
import use_case.delete_item.DeleteItemInputData;

public class DeleteItemController {
    private final DeleteItemInputBoundary deleteItemInteractor;

    public DeleteItemController(DeleteItemInputBoundary deleteItemInteractor) {
        this.deleteItemInteractor = deleteItemInteractor;
    }

    public void execute(String itemId) {
        final DeleteItemInputData inputData = new DeleteItemInputData(itemId);
        deleteItemInteractor.execute(inputData);
    }
}
