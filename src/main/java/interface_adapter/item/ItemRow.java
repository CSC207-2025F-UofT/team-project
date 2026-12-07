package interface_adapter.item;

/**
 * One item as a screen draws it: on a button in the inventory, or on a
 * "Pick up" button.
 *
 * @param usable false for an item that works on its own, like the Cheat Sheet
 */
public record ItemRow(String id, String name, String description, boolean usable) {
}
