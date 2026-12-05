package use_case.generate_outfit;

import entity.ClothingItem;

import java.util.List;

/**
 * TODO: ZAHRAA
 */
public interface GenerateOutfitDataAccessInterface {
    List<ClothingItem> getAllItems();
    String getCurrentUsername();
}
