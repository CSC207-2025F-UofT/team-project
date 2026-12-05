package use_case.algorithm;

import entity.ClothingItem;
import java.util.List;

/**
 * Data access interface for retrieving clothing items from the closet.
 */

/**
 * TODO: SOFIAA
 */
public interface AlgorithmDataAccessInterface {
    /**
     * Every item in one user's closet.
     *
     * @param username whose closet
     * @return a copy of their items (empty if they have none)
     */
    List<ClothingItem> getAllItems(String username);

    /**
     * Finds one item by its id.
     *
     * @param username whose closet
     * @param itemId   e.g. "c001"
     * @return the item, or null if there's no such id
     */
    ClothingItem getItemById(String username, String itemId);

    }
