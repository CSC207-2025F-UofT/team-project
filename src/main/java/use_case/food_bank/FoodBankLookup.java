package use_case.food_bank;

import entity.FoodItem;

import java.util.List;

/** Read-only access to foods in the local Food Bank. */
public interface FoodBankLookup {

    List<FoodItem> getAllFoods();

    /** Returns the food with the given ID, or null if it does not exist. */
    FoodItem getFoodById(String foodId);
}
