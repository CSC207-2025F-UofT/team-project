package use_case.meal_generator.generate_meal;

import java.util.function.BooleanSupplier;

/** Exposes the operations for loading ingredient choices and generating a recipe. */
public interface GenerateMealInputBoundary {
    void loadIngredients();

    /**
     * Applies an ingredient correction and recalculates the generated recipe.
     *
     * @param correction identifies the recipe and ingredient and supplies the
     *                   corrected portion weight and nutrition values
     */
    void correctIngredient(GenerateMealInputData.IngredientCorrection correction);

    default void execute(GenerateMealInputData inputData) throws InterruptedException {
        execute(inputData, () -> true);
    }

    /**
     * Generates recipe results for the selected ingredients and calorie target.
     *
     * @param inputData the recipe generation request
     * @param isCurrent supplies whether the request is still current when its
     *                  result is ready to be published
     * @throws InterruptedException if recipe generation is interrupted
     */
    void execute(GenerateMealInputData inputData, BooleanSupplier isCurrent) throws InterruptedException;
}
