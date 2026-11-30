package use_case.shopping_list;

import entity.ShoppingList;

import java.io.IOException;

public interface ShoppingListDataAccessInterface {
    /** Checks names without regard to letter case. */
    boolean existsByName(String listName) throws IOException;

    /**
     * Returns an independent copy, or null if no matching list exists.
     * Name matching ignores letter case.
     * Changes require saveList to persist.
     */
    ShoppingList getList(String listName) throws IOException;

    /**
     * Creates or replaces a list by name, ignoring letter case.
     * If saving fails, the previously stored list remains unchanged.
     */
    void saveList(ShoppingList shoppingList) throws IOException;
}
