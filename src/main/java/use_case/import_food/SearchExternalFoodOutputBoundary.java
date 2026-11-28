package use_case.import_food;

import entity.FoodItem;
import java.util.List;

public interface SearchExternalFoodOutputBoundary {
    void presentResults(SearchExternalFoodOutputData outputData);

    void presentFood(FoodItem food);

    void presentCatalog(List<FoodItem> foods);

    void presentSearchFailure(String message);

    void presentSelectionFailure(String message);
}
