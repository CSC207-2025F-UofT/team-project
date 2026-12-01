package use_case.undo_edit;

import java.util.List;

/**
 * The recipe as it is after the undo, as plain values. The two ingredient
 * lists line up by position: row i is ingredientNames[i] with
 * ingredientMeasures[i]. Immutable.
 */
public class UndoEditOutputData {
    private final String apiId;
    private final String name;
    private final int servings;
    private final String notes;
    private final List<String> ingredientNames;
    private final List<String> ingredientMeasures;

    /**
     * Creates the output data.
     *
     * @param apiId              the TheMealDB id of the recipe
     * @param name               the recipe name
     * @param servings           the serving count after the undo
     * @param notes              the user notes after the undo
     * @param ingredientNames    the ingredient names after the undo, in order
     * @param ingredientMeasures the ingredient measures after the undo, in order
     */
    public UndoEditOutputData(String apiId, String name, int servings, String notes,
                              List<String> ingredientNames, List<String> ingredientMeasures) {
        this.apiId = apiId;
        this.name = name;
        this.servings = servings;
        this.notes = notes;
        this.ingredientNames = List.copyOf(ingredientNames);
        this.ingredientMeasures = List.copyOf(ingredientMeasures);
    }

    public String getApiId() {
        return apiId;
    }

    public String getName() {
        return name;
    }

    public int getServings() {
        return servings;
    }

    public String getNotes() {
        return notes;
    }

    /**
     * Returns the ingredient names after the undo, in order.
     *
     * @return a read-only list of names
     */
    public List<String> getIngredientNames() {
        return ingredientNames;
    }

    /**
     * Returns the ingredient measures after the undo, in the same order as the names.
     *
     * @return a read-only list of measures
     */
    public List<String> getIngredientMeasures() {
        return ingredientMeasures;
    }
}
