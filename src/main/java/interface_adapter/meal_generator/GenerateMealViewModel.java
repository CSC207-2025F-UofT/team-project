package interface_adapter.meal_generator;

import use_case.meal_generator.generate_meal.GenerateMealOutputData.GeneratedDish;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import use_case.meal_generator.generate_meal.recipe_search.RecipeNutrition;

/** Stores display-ready ingredient choices, recipe candidates, and search status. */
public final class GenerateMealViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private List<Ingredient> ingredients = List.of();
    private List<Recipe> recipes = List.of();
    private String searchMessage = "";

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public void addIngredientChoicesListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("ingredients", listener);
    }

    void setIngredients(List<Ingredient> ingredients) {
        List<Ingredient> previous = this.ingredients;
        this.ingredients = List.copyOf(ingredients);
        changes.firePropertyChange("ingredients", previous, this.ingredients);
    }

    public List<Recipe> getRecipes() {
        return recipes;
    }

    public String getSearchMessage() {
        return searchMessage;
    }

    // Keep the single-recipe view working until it is converted to tabs.
    public String getTableTitle() {
        return recipes.isEmpty() ? "Generated portions" : recipes.get(0).tableTitle;
    }

    public String getStatus() {
        return recipes.isEmpty() ? searchMessage : recipes.get(0).summary;
    }

    public String getRecipeTitle() {
        return recipes.isEmpty() ? "" : recipes.get(0).title;
    }

    public String getMissingIngredients() {
        return recipes.isEmpty() ? "" : recipes.get(0).missingIngredients;
    }

    public List<Row> getRows() {
        return recipes.isEmpty() ? List.of() : recipes.get(0).rows;
    }

    public void addResultListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("result", listener);
    }

    void setResult(List<Recipe> recipes, String searchMessage) {
        this.recipes = List.copyOf(recipes);
        this.searchMessage = searchMessage;
        changes.firePropertyChange("result", null, this);
    }

    public void addIngredientCorrectionListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("ingredientCorrection", listener);
    }

    void publishIngredientCorrection(int index, RecipeNutrition previous, Recipe recipe, String message) {
        if (index < 0 || index >= recipes.size() || recipes.get(index).nutrition != previous) {
            return;
        }
        if (recipe != null) {
            List<Recipe> corrected = new ArrayList<>(recipes);
            corrected.set(index, recipe);
            recipes = List.copyOf(corrected);
        }
        changes.firePropertyChange("ingredientCorrection", index, message);
    }

    public void addMealSlotChoicesListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("mealSlotChoices", listener);
    }

    void publishMealSlotChoices(MealSlotChoices choices) {
        changes.firePropertyChange("mealSlotChoices", null, choices);
    }

    public void addSaveResultListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("saveResult", listener);
    }

    void publishSaveResult(SaveResult result) {
        changes.firePropertyChange("saveResult", null, result);
    }

    /** Display data for one recipe tab. */
    public static final class Recipe {
        public final List<String> dishPreview;
        final GeneratedDish generatedDish;
        public final String saveUnavailableReason;
        public final String tabTitle;
        public final String title;
        public final String tableTitle;
        public final String summary;
        public final String missingIngredients;
        public final List<Row> rows;
        public final String instructions;
        public final String originalSummary;
        public final boolean adjusted;
        public final boolean canSkipMissingWeights;
        public final List<IngredientDetails> ingredientDetails;
        final RecipeNutrition nutrition;

        Recipe(String tabTitle, String title, String tableTitle, String summary,
               String missingIngredients, List<Row> rows, String instructions,
               List<String> dishPreview, GeneratedDish generatedDish, String saveUnavailableReason,
               String originalSummary, boolean adjusted, List<IngredientDetails> ingredientDetails, RecipeNutrition nutrition) {
            this.tabTitle = tabTitle;
            this.title = title;
            this.tableTitle = tableTitle;
            this.summary = summary;
            this.missingIngredients = missingIngredients;
            this.rows = List.copyOf(rows);
            this.instructions = instructions;
            this.dishPreview = List.copyOf(dishPreview);
            this.originalSummary = originalSummary;
            this.adjusted = adjusted;
            this.ingredientDetails = List.copyOf(ingredientDetails);
            this.nutrition = nutrition;
            this.canSkipMissingWeights = nutrition != null && nutrition.canSkipMissingWeights();
            this.generatedDish = generatedDish;
            this.saveUnavailableReason = saveUnavailableReason;
        }

        public boolean isIncomplete() {
            return generatedDish != null && generatedDish.isIncomplete();
        }

        public boolean canSave() {
            return generatedDish != null;
        }
    }

    /** Display data and editable references for one original recipe row. */
    public static final class IngredientDetails {
        public final String measure;
        public final String weightStatus;
        public final String nutritionStatus;
        public final boolean skipped;
        public final List<String> inputs;

        IngredientDetails(String measure, String weightStatus, String nutritionStatus,
                          boolean skipped, List<String> inputs) {
            this.measure = measure;
            this.weightStatus = weightStatus;
            this.nutritionStatus = nutritionStatus;
            this.skipped = skipped;
            this.inputs = List.copyOf(inputs);
        }
    }

    /** Data for the save dialog's meal-slot selector. */
    public static final class MealSlotChoices {
        public final LocalDate date;
        public final List<MealSlotOption> options;
        public final String message;

        MealSlotChoices(LocalDate date, List<MealSlotOption> options, String message) {
            this.date = date;
            this.options = List.copyOf(options);
            this.message = message;
        }
    }

    public static final class MealSlotOption {
        public final String id;
        public final String name;

        MealSlotOption(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static final class SaveResult {
        public final boolean success;
        public final String message;

        SaveResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public static final class Ingredient {
        private final String foodId;
        private final String name;
        private final String calories;

        Ingredient(String foodId, String name, String calories) {
            this.foodId = foodId;
            this.name = name;
            this.calories = calories;
        }

        public String getFoodId() {
            return foodId;
        }

        public String getName() {
            return name;
        }

        public String getLabel() {
            return name + " (" + calories + ")";
        }
    }

    public static final class Row {
        public final String ingredient;
        public final String amount;
        public final String calories;
        public final String protein;
        public final String carbs;
        public final String fat;

        Row(String ingredient, String amount, String calories, String protein, String carbs, String fat) {
            this.ingredient = ingredient;
            this.amount = amount;
            this.calories = calories;
            this.protein = protein;
            this.carbs = carbs;
            this.fat = fat;
        }
    }
}
