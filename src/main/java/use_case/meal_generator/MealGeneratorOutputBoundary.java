package use_case.meal_generator;

import entity.FoodItem;

import java.util.List;

public interface MealGeneratorOutputBoundary {
    void prepareIngredientChoices(List<FoodItem> foods);

    void prepareRecipeView(MealGeneratorOutputData result);

    void prepareRecipeFailure(String message);
}
