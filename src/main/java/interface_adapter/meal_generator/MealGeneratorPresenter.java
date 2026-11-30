package interface_adapter.meal_generator;

import entity.FoodItem;
import use_case.meal_generator.MealGeneratorOutputBoundary;
import use_case.meal_generator.RecipeSearchResult;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class MealGeneratorPresenter implements MealGeneratorOutputBoundary {
    private final MealGeneratorViewModel viewModel;

    public MealGeneratorPresenter(MealGeneratorViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareIngredientChoices(List<FoodItem> foods) {
        viewModel.setIngredients(foods.stream()
                .map(food -> new MealGeneratorViewModel.Ingredient(food,
                        food.getName() + " (" + format(food.getNutritionPer100g().getCalories()) + " kcal per 100 g)"))
                .collect(Collectors.toList()));
    }

    @Override
    public void prepareRecipeFailure(String message) {
        viewModel.setResult("Generated portions", "Could not generate a meal. " + message, List.of());
    }

    @Override
    public void prepareRecipeView(RecipeSearchResult result) {
        String tableTitle = result.calories == null ? "Original recipe amounts" : "Scaled recipe amounts";
        String summary = result.title + " (" + result.source + ")";
        if (result.calories == null) {
            summary += " | Complete nutrition unavailable.";
        } else if (result.mainIngredientsOnly) {
            summary += " | Main ingredients: " + format(result.calories)
                    + " kcal. Seasonings are excluded from this total.";
        } else {
            summary += " | Estimated total " + format(result.calories) + " kcal";
        }
        if (result.missingIngredients) {
            summary += " | Missing ingredients: " + String.join(", ", result.missingIngredientNames);
        }

        List<MealGeneratorViewModel.Row> rows = new ArrayList<>();
        for (RecipeSearchResult.Row row : result.rows) {
            String amount = row.grams == null
                    ? (row.originalMeasure.isBlank() ? "—" : row.originalMeasure)
                    : format(row.grams) + " g";
            String calories = row.calories == null ? "—" : format(row.calories);
            rows.add(new MealGeneratorViewModel.Row(row.ingredient, amount, calories));
        }
        viewModel.setResult(tableTitle, summary, rows);
    }

    private String format(double value) {
        String pattern = (value > 0 && value < 0.01) || value >= 1e7 ? "0.##E0" : "0.##";
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
    }
}
