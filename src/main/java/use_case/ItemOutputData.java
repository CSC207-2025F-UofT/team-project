package use_case;

import java.util.ArrayList;
import java.util.List;

import entity.Item;

/**
 * What a screen needs to know about one item. The item use cases hand
 * these out, so no view ever has to look an item up itself.
 *
 * @param usable false for an item that works on its own (the Cheat Sheet
 *               is used by the midterm), so there is nothing to press
 */
public record ItemOutputData(String id, String name, String description, boolean usable) {

    /** Looks each id up and describes it, keeping the order of the ids. */
    public static List<ItemOutputData> describe(List<String> itemIds, ItemDataAccessInterface items) {
        List<ItemOutputData> described = new ArrayList<ItemOutputData>();
        for (String itemId : itemIds) {
            Item item = items.getItem(itemId);
            if (item == null) {
                // A saved game can hold an item the data file no longer has.
                described.add(new ItemOutputData(itemId, itemId, "", false));
            } else {
                described.add(new ItemOutputData(itemId, item.getName(), item.getDescription(),
                        item.hasEffect()));
            }
        }
        return described;
    }
}
