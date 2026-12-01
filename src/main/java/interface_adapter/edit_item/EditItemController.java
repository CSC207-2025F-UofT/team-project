package interface_adapter.edit_item;

import entity.Unit;
import use_case.edit_item.EditItemInputBoundary;
import use_case.edit_item.EditItemInputData;

public class EditItemController {
    private final EditItemInputBoundary editItemInteractor;

    public EditItemController(EditItemInputBoundary editItemInteractor) {
        this.editItemInteractor = editItemInteractor;
    }

    public void execute(String itemId, String name, String amount,
                        Unit unit, String expiryDate) {
        final EditItemInputData inputData =
                new EditItemInputData(itemId, name, amount, unit, expiryDate);
        editItemInteractor.execute(inputData);
    }
}
