package interface_adapter.item;

import java.util.List;

import interface_adapter.ViewModel;

/**
 * The view model behind the "Pick up" buttons: what can still be picked
 * up today at the building the player is in.
 */
public final class PickupViewModel extends ViewModel<List<ItemRow>> {
    public PickupViewModel() {
        super("pickups");
        setState(List.of());
    }
}
