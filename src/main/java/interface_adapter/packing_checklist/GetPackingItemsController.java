package interface_adapter.packing_checklist;

import use_case.packing_checklist.GetPackingItemsInputBoundary;
import use_case.packing_checklist.GetPackingItemsInputData;

public class GetPackingItemsController {

    private final GetPackingItemsInputBoundary interactor;

    public GetPackingItemsController(
            GetPackingItemsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String userId, String tripId) {

        interactor.execute(
                new GetPackingItemsInputData(userId, tripId));
    }
}
