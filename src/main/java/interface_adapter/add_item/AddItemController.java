package interface_adapter.add_item;

import entity.Unit;
import use_case.add_item.AddItemInputBoundary;
import use_case.add_item.AddItemInputData;

public class AddItemController {
    private final AddItemInputBoundary addItemInteractor;

    public AddItemController(AddItemInputBoundary addItemInteractor) {
        this.addItemInteractor = addItemInteractor;
    }

    public void execute(String name, String amount, Unit unit, String expiryDate) {
        final AddItemInputData inputData =
                new AddItemInputData(name, amount, unit, expiryDate);
        addItemInteractor.execute(inputData);
    }
}
