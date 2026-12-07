package interface_adapter.item;

import use_case.collect_item.CollectItemInputBoundary;
import use_case.collect_item.CollectItemInputData;
import use_case.use_item.UseItemInputBoundary;
import use_case.use_item.UseItemInputData;

/** Turns the "Pick up" and "Use" buttons into calls on the two item use cases. */
public final class ItemController {
    private final CollectItemInputBoundary collectItemInteractor;
    private final UseItemInputBoundary useItemInteractor;

    public ItemController(CollectItemInputBoundary collectItemInteractor,
                          UseItemInputBoundary useItemInteractor) {
        this.collectItemInteractor = collectItemInteractor;
        this.useItemInteractor = useItemInteractor;
    }

    /** The player may have moved, so check what can be picked up here. */
    public void lookAround() {
        collectItemInteractor.lookAround();
    }

    public void collect(String itemId) {
        collectItemInteractor.execute(new CollectItemInputData(itemId));
    }

    public void use(String itemId) {
        useItemInteractor.execute(new UseItemInputData(itemId));
    }
}
