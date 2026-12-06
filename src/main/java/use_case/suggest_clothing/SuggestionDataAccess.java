package use_case.suggest_clothing;

import entity.ClothingItem;

import java.util.List;

/** Read-only access to the wardrobe that suggestions need. */
public interface SuggestionDataAccess {
    List<ClothingItem> getClothing();
}

