package use_case.browse_closet;

import entity.ClothingItem;
import java.util.List;

/**
 * TODO: RIE
 */
public interface BrowseClosetDataAccessInterface {
    List<ClothingItem> getAllItems();
}