package use_case;

import entity.Item;

/** Where the item definitions come from. Shared by the two item use cases. */
public interface ItemDataAccessInterface {
    /** @return the item with this id, or null if there is none */
    Item getItem(String itemId);
}
