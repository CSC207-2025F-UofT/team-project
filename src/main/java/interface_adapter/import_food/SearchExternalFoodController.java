package interface_adapter.import_food;

import use_case.import_food.SearchExternalFoodInputBoundary;
import use_case.import_food.SearchExternalFoodInputData;

public final class SearchExternalFoodController {
    private final SearchExternalFoodInputBoundary useCase;

    public SearchExternalFoodController(SearchExternalFoodInputBoundary useCase) {
        this.useCase = useCase;
    }

    public void search(String keyword) {
        useCase.execute(new SearchExternalFoodInputData(keyword));
    }

    public void select(SearchExternalFoodViewModel.Option option) {
        useCase.select(option == null ? null : option.getMatch());
    }

    public void loadCatalog() {
        useCase.loadCatalog();
    }
}
