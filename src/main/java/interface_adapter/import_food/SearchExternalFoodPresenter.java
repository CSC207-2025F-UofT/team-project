package interface_adapter.import_food;

import entity.FoodItem;
import use_case.import_food.FoodSearchMatch;
import use_case.import_food.SearchExternalFoodOutputBoundary;
import use_case.import_food.SearchExternalFoodOutputData;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class SearchExternalFoodPresenter implements SearchExternalFoodOutputBoundary {
    private final SearchExternalFoodViewModel viewModel;

    public SearchExternalFoodPresenter(SearchExternalFoodViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void presentResults(SearchExternalFoodOutputData outputData) {
        List<SearchExternalFoodViewModel.Option> options = new ArrayList<>();
        for (FoodSearchMatch match : outputData.getMatches()) {
            String source = match.getLocalFood() == null ? "USDA" : "Food Bank";
            options.add(new SearchExternalFoodViewModel.Option(match, match.getName() + " (" + source + ")"));
        }
        viewModel.setSearchResult(options, options.isEmpty() ? "No matching foods found."
                : "Select a result and click Add ingredient.");
    }

    @Override
    public void presentFood(FoodItem food) {
        viewModel.setSelection(toIngredient(food), null);
    }

    @Override
    public void presentCatalog(List<FoodItem> foods) {
        viewModel.setCatalog(foods.stream().map(this::toIngredient).collect(Collectors.toList()));
    }

    @Override
    public void presentSearchFailure(String message) {
        viewModel.setSearchResult(List.of(), message);
    }

    @Override
    public void presentSelectionFailure(String message) {
        viewModel.setSelection(null, message);
    }

    private SearchExternalFoodViewModel.Ingredient toIngredient(FoodItem food) {
        DecimalFormat format = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
        String calories = format.format(food.getNutritionPer100g().getCalories());
        return new SearchExternalFoodViewModel.Ingredient(food,
                food.getName() + " (" + calories + " kcal per 100 g)");
    }
}
