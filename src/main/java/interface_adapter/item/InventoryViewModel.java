package interface_adapter.item;

import interface_adapter.ViewModel;

/**
 * The view model behind the inventory row. It is not a screen of its own:
 * every InventoryPanel listens to it and redraws itself.
 */
public final class InventoryViewModel extends ViewModel<InventoryState> {
    public InventoryViewModel() {
        super("inventory");
        setState(InventoryState.empty());
    }
}
