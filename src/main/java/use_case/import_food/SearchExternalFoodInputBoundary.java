package use_case.import_food;

public interface SearchExternalFoodInputBoundary {
    void execute(SearchExternalFoodInputData inputData);

    void select(FoodSearchMatch match);

    void loadCatalog();
}
