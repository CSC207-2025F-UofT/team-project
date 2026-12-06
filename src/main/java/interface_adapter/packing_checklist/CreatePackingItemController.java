package interface_adapter.packing_checklist;

import use_case.packing_checklist.CreatePackingItemInputBoundary;
import use_case.packing_checklist.CreatePackingItemInputData;

public class CreatePackingItemController {

    private final CreatePackingItemInputBoundary interactor;

    public CreatePackingItemController(
            CreatePackingItemInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(
            String userId,
            String tripId,
            String name,
            int quantity) {

        CreatePackingItemInputData inputData =
                new CreatePackingItemInputData(
                        userId,
                        tripId,
                        name,
                        quantity
                );

        interactor.execute(inputData);
    }
}
