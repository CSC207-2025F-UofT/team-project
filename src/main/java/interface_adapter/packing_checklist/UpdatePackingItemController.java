package interface_adapter.packing_checklist;

import use_case.packing_checklist.UpdatePackingItemInputBoundary;
import use_case.packing_checklist.UpdatePackingItemInputData;

public class UpdatePackingItemController {

    private final UpdatePackingItemInputBoundary interactor;

    public UpdatePackingItemController(
            UpdatePackingItemInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(
            String userId,
            String itemId,
            String name,
            int quantity) {

        interactor.execute(new UpdatePackingItemInputData(
                userId, itemId, name, quantity));
    }
}
