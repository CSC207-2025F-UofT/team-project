package data_access;

import entity.FoodItem;
import use_case.food_bank.FoodBankLookup;
import use_case.meal_generator.generate_meal.GenerateMealDataAccessInterface;

import java.util.List;

/** Provides the Meal Generator with read-only access to the shared Food Bank. */
public final class GenerateMealDataAccessAdapter implements GenerateMealDataAccessInterface {
    private final FoodBankLookup foodBank;

    public GenerateMealDataAccessAdapter(FoodBankLookup foodBank) {
        this.foodBank = foodBank;
    }

    @Override
    public List<FoodItem> getAllFoods() {
        return foodBank.getAllFoods();
    }

    @Override
    public FoodItem getFoodById(String foodId) {
        return foodBank.getFoodById(foodId);
    }
}
