package interface_adapter.meal_generator;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** Stores display-ready ingredient choices, recipe rows, and status text for the view. */
public final class MealGeneratorViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private List<Ingredient> ingredients = List.of();
    private String tableTitle = "Generated portions";
    private String status = "";
    private List<Row> rows = List.of();

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = List.copyOf(ingredients);
    }

    public String getTableTitle() {
        return tableTitle;
    }

    public String getStatus() {
        return status;
    }

    public List<Row> getRows() {
        return rows;
    }

    public void addResultListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("result", listener);
    }

    void setResult(String title, String status, List<Row> rows) {
        tableTitle = title;
        this.status = status;
        this.rows = List.copyOf(rows);
        changes.firePropertyChange("result", null, this);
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

        Row(String ingredient, String amount, String calories) {
            this.ingredient = ingredient;
            this.amount = amount;
            this.calories = calories;
        }
    }
}
