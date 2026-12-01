package use_case.view_recipe_details;

/**
 * One ingredient row as plain values, so ingredients can reach the presenter
 * without exposing the Ingredient entity.
 */
public class IngredientDetail {

    private final String name;
    private final String measure;

    /**
     * Creates one ingredient row.
     *
     * @param name    the ingredient name, such as "Soy Sauce"
     * @param measure the amount, such as "3/4 cup"
     */
    public IngredientDetail(String name, String measure) {
        this.name = name;
        this.measure = measure;
    }

    /**
     * Returns the ingredient name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the amount of the ingredient.
     *
     * @return the measure
     */
    public String getMeasure() {
        return measure;
    }
}
