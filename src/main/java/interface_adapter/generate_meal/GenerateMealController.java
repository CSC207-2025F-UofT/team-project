package interface_adapter.generate_meal;

import use_case.meal_generator.generate_meal.GenerateMealInputBoundary;
import use_case.meal_generator.generate_meal.GenerateMealInputData;
import use_case.meal_generator.generate_meal.GenerateMealOutputData.GeneratedDish;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputBoundary;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputData;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputData.DishSnapshot;

import java.time.LocalDate;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Routes recipe searches and generated-dish saves to their input boundaries. */
public final class GenerateMealController {
    private final GenerateMealInputBoundary useCase;
    private final SaveGeneratedDishInputBoundary saveGeneratedDish;

    public GenerateMealController(GenerateMealInputBoundary useCase,
                                  SaveGeneratedDishInputBoundary saveGeneratedDish) {
        this.useCase = useCase;
        this.saveGeneratedDish = saveGeneratedDish;
    }

    public void loadIngredients() {
        useCase.loadIngredients();
    }

    public void loadMealSlots(LocalDate date) {
        saveGeneratedDish.loadMealSlots(date);
    }

    public void saveDish(LocalDate date, String mealSlotId, GenerateMealViewModel.Recipe recipe) {
        GeneratedDish generated = recipe.generatedDish;
        DishSnapshot snapshot = generated == null ? null
                : new DishSnapshot(generated.title, generated.grams, generated.nutrition);
        saveGeneratedDish.execute(new SaveGeneratedDishInputData(date, mealSlotId, snapshot));
    }

    public void searchRecipes(List<String> foodIds, double targetCalories)
            throws InterruptedException {
        searchRecipes(foodIds, targetCalories, () -> true);
    }

    public void searchRecipes(List<String> foodIds, double targetCalories, BooleanSupplier isCurrent)
            throws InterruptedException {
        useCase.execute(new GenerateMealInputData(foodIds, targetCalories), isCurrent);
    }
}
