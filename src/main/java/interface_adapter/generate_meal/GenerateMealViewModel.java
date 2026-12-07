package interface_adapter.generate_meal;

import use_case.meal_generator.generate_meal.GenerateMealOutputData.GeneratedDish;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;
import java.util.List;

/** Stores display-ready ingredient choices, recipe candidates, and search status. */
public final class GenerateMealViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private List<Ingredient> ingredients = List.of();
    private List<Recipe> recipes = List.of();
    private String searchMessage = "";

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = List.copyOf(ingredients);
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

        Recipe(String tabTitle, String title, String tableTitle, String summary,
               String missingIngredients, List<Row> rows, String instructions,
               List<String> dishPreview, GeneratedDish generatedDish, String saveUnavailableReason) {
            this.tabTitle = tabTitle;
            this.title = title;
            this.tableTitle = tableTitle;
            this.summary = summary;
            this.missingIngredients = missingIngredients;
            this.rows = List.copyOf(rows);
            this.instructions = instructions;
            this.dishPreview = List.copyOf(dishPreview);
            this.generatedDish = generatedDish;
            this.saveUnavailableReason = saveUnavailableReason;
        }

        public boolean canSave() {
            return generatedDish != null;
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
        private final String label;

        Ingredient(String foodId, String label) {
            this.foodId = foodId;
            this.label = label;
        }

        public String getFoodId() {
            return foodId;
        }

        public String getLabel() {
            return label;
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
