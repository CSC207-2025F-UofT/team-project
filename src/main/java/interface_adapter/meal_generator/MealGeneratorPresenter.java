package interface_adapter.meal_generator;

import use_case.meal_generator.generate.MealGeneratorOutputBoundary;
import use_case.meal_generator.generate.MealGeneratorOutputData;
import use_case.meal_generator.generate.MealGeneratorOptionsOutputData;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/** Formats use-case output for display and publishes it through the injected UI executor. */
public final class MealGeneratorPresenter implements MealGeneratorOutputBoundary {
    private final MealGeneratorViewModel viewModel;
    private final Executor uiExecutor;

    public MealGeneratorPresenter(MealGeneratorViewModel viewModel, Executor uiExecutor) {
        this.viewModel = viewModel;
        this.uiExecutor = uiExecutor;
    }

    @Override
    public void prepareIngredientChoices(MealGeneratorOptionsOutputData choices) {
        List<MealGeneratorViewModel.Ingredient> ingredients = choices.getOptions().stream()
                .map(choice -> new MealGeneratorViewModel.Ingredient(choice.getFoodId(),
                        choice.getName() + " (" + format(choice.getCaloriesPer100g()) + " kcal per 100 g)"))
                .collect(Collectors.toList());
        uiExecutor.execute(() -> viewModel.setIngredients(ingredients));
    }

    @Override
    public void prepareRecipeFailure(RecipeFailureReason reason) {
        String message;
        switch (reason) {
            case INVALID_REQUEST:
                message = "Recipe search information is required.";
                break;
            case INVALID_INGREDIENT_SELECTION:
                message = "Select at least one valid ingredient.";
                break;
            case INVALID_TARGET:
                message = "Enter a positive, finite calorie target.";
                break;
            case STALE_FOOD_SELECTION:
                message = "A selected ingredient is no longer in your Food Bank. "
                        + "Refresh the ingredient list and try again.";
                break;
            case SEARCH_FAILED:
            default:
                message = "No recipe could be loaded. Try different ingredients or try again later.";
                break;
        }
        publishResult("Generated portions", "Could not generate a meal. " + message, List.of());
    }

    @Override
    public void prepareRecipeView(MealGeneratorOutputData result) {
        String tableTitle = result.calories == null ? "Original recipe amounts" : "Scaled recipe amounts";
        String summary = result.title + " (" + result.source + ")";
        if (result.calories == null) {
            summary += " | Complete nutrition unavailable.";
        } else {
            summary += " | Main ingredients: " + format(result.calories)
                    + " kcal. Seasonings are excluded from this total.";
        }
        if (!result.missingIngredientNames.isEmpty()) {
            summary += " | Missing ingredients: " + String.join(", ", result.missingIngredientNames);
        }

        List<MealGeneratorViewModel.Row> rows = new ArrayList<>();
        for (MealGeneratorOutputData.Row row : result.rows) {
            String amount;
            if (row.grams != null) {
                amount = format(row.grams) + " g";
            } else if (row.originalMeasure.isBlank()) {
                amount = "—";
            } else {
                amount = row.originalMeasure;
                if (result.calories != null) {
                    amount += " (original)";
                }
            }
            String calories = row.calories == null ? "—" : format(row.calories);
            rows.add(new MealGeneratorViewModel.Row(row.ingredient, amount, calories));
        }
        publishResult(tableTitle, summary, rows);
    }

    private void publishResult(String title, String status, List<MealGeneratorViewModel.Row> rows) {
        uiExecutor.execute(() -> viewModel.setResult(title, status, rows));
    }

    private String format(double value) {
        String pattern = (value > 0 && value < 0.01) || value >= 1e7 ? "0.##E0" : "0.##";
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
    }
}
