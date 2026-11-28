package interface_adapter.import_food;

import entity.FoodItem;
import use_case.import_food.FoodSearchMatch;

import java.util.List;

public final class SearchExternalFoodViewModel {
    private List<Option> options = List.of();
    private String searchStatus = "";
    private Ingredient selectedFood;
    private String selectionError;
    private List<Ingredient> catalog = List.of();

    public List<Option> getOptions() {
        return options;
    }

    public String getSearchStatus() {
        return searchStatus;
    }

    public Ingredient getSelectedFood() {
        return selectedFood;
    }

    public String getSelectionError() {
        return selectionError;
    }

    public List<Ingredient> getCatalog() {
        return catalog;
    }

    void setSearchResult(List<Option> options, String status) {
        this.options = List.copyOf(options);
        searchStatus = status;
        selectedFood = null;
        selectionError = null;
    }

    void setSelection(Ingredient food, String error) {
        selectedFood = food;
        selectionError = error;
    }

    void setCatalog(List<Ingredient> catalog) {
        this.catalog = List.copyOf(catalog);
    }

    public static final class Ingredient {
        public final FoodItem food;
        public final String label;

        Ingredient(FoodItem food, String label) {
            this.food = food;
            this.label = label;
        }
    }

    public static final class Option {
        private final FoodSearchMatch match;
        private final String label;

        Option(FoodSearchMatch match, String label) {
            this.match = match;
            this.label = label;
        }

        FoodSearchMatch getMatch() {
            return match;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
