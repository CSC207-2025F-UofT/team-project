package use_case.meal_generator.generate;

/** Exposes the operations for loading ingredient choices and generating a recipe. */
public interface MealGeneratorInputBoundary {
    void loadIngredients();

    void execute(MealGeneratorInputData inputData) throws InterruptedException;
}
