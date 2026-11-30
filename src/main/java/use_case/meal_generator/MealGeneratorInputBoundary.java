package use_case.meal_generator;

public interface MealGeneratorInputBoundary {
    void loadIngredients();

    void execute(MealGeneratorInputData inputData) throws InterruptedException;
}
