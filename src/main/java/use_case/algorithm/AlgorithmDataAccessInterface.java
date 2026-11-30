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
     * Retrieves all clothing items currently available in the user's closet.
     *
     * @return a list of {@link ClothingItem} objects in the closet
     */
    List<ClothingItem> getAllItems();

    /**
     * Retrieves a single clothing item by its identifier.
     *
     * @param id unique identifier of the clothing item
     * @return the matching {@link ClothingItem}, or {@code null} if not found
     */
    ClothingItem getItemById(String id);

    }
