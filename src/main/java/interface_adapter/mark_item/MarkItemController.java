package interface_adapter.mark_item;

import entity.EventType;
import use_case.mark_item.MarkItemInputBoundary;
import use_case.mark_item.MarkItemInputData;

public class MarkItemController {
    private final MarkItemInputBoundary markItemInteractor;

    public MarkItemController(MarkItemInputBoundary markItemInteractor) {
        this.markItemInteractor = markItemInteractor;
    }

    public void execute(String itemId, EventType eventType) {
        final MarkItemInputData inputData = new MarkItemInputData(itemId, eventType);
        markItemInteractor.execute(inputData);
    }
}
