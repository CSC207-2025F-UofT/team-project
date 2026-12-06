package interface_adapter.item;

import java.util.List;

/**
 * What the inventory row shows.
 *
 * @param items    what the player is carrying, in the order it was picked up
 * @param capacity how many items fit in the inventory
 * @param message  the last thing that happened to an item, e.g. "You picked
 *                 up Coffee."; empty when there is nothing to say
 */
public record InventoryState(List<ItemRow> items, int capacity, String message) {
    public InventoryState {
        items = List.copyOf(items);
    }

    public static InventoryState empty() {
        return new InventoryState(List.of(), 0, "");
    }
}
