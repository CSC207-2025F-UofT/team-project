package use_case.meal_generator.generate_meal;

/** Exposes the operations for loading ingredient choices and generating a recipe. */
public interface GenerateMealInputBoundary {
    void loadIngredients();

    void execute(GenerateMealInputData inputData) throws InterruptedException;
}
