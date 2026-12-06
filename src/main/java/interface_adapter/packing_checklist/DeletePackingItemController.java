package interface_adapter.packing_checklist;

import use_case.packing_checklist.DeletePackingItemInputBoundary;
import use_case.packing_checklist.DeletePackingItemInputData;

public class DeletePackingItemController {

    private final DeletePackingItemInputBoundary interactor;

    public DeletePackingItemController(
            DeletePackingItemInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String userId, String itemId) {
        interactor.execute(
                new DeletePackingItemInputData(userId, itemId));
    }
}
