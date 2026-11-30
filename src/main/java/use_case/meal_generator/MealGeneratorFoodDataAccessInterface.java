package use_case.meal_generator;

import entity.FoodItem;

import java.util.List;

public interface MealGeneratorFoodDataAccessInterface {
    List<FoodItem> getAllFoods();
}
