package use_case.add_clothing;

import entity.ClothingItem;
import java.util.List;

/** Database teammate implements this port. Failed writes must not partially change data. */
public interface WardrobeRepository {
    List<ClothingItem> getClothing();
    void saveClothing(ClothingItem item);
    /** Replaces the stored item that has the same id. */
    void updateClothing(ClothingItem item);
    /**
     * Removes the item and every reference to it in outfits, in one atomic step.
     * Outfits left without any clothing are deleted too.
     */
    void deleteClothing(String clothingId);
}
