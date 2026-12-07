package use_case.browse_closet;

import entity.ClothingItem;
import java.util.List;

/**
 * The data access interface for the browse closet use case.
 */
public interface BrowseClosetDataAccessInterface {
  List<ClothingItem> getAllItems();
}
