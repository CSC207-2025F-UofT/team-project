package use_case.view_recipe_details;

import java.util.List;

/**
 * The output data for the View Recipe Details use case: everything the details
 * pop-up shows. Holds plain values, never a Recipe.
 */
public class ViewRecipeDetailsOutputData {

    private final String apiId;
    private final String name;
    private final String category;
    private final String imageUrl;
    private final String instructions;
    private final int servings;
    private final String notes;
    private final boolean saved;
    private final List<IngredientDetail> ingredients;

    /**
     * Creates the output data for one recipe.
     *
     * @param apiId        the TheMealDB id of the recipe
     * @param name         the recipe name
     * @param category     the category, such as "Chicken"
     * @param imageUrl     the link to the recipe's picture
     * @param instructions the cooking steps
     * @param servings     the serving count
     * @param notes        the user notes
     * @param saved        true if the recipe is in the user's collection
     * @param ingredients  the ingredient rows, in order
     */
    public ViewRecipeDetailsOutputData(String apiId, String name, String category,
                                       String imageUrl, String instructions, int servings,
                                       String notes, boolean saved,
                                       List<IngredientDetail> ingredients) {
        this.apiId = apiId;
        this.name = name;
        this.category = category;
        this.imageUrl = imageUrl;
        this.instructions = instructions;
        this.servings = servings;
        this.notes = notes;
        this.saved = saved;
        this.ingredients = List.copyOf(ingredients);
    }

    /**
     * Returns the TheMealDB id of the recipe.
     *
     * @return the recipe's apiId
     */
    public String getApiId() {
        return apiId;
    }

    /**
     * Returns the recipe name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the recipe category.
     *
     * @return the category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the link to the recipe's picture.
     *
     * @return the image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Returns the cooking steps.
     *
     * @return the instructions
     */
    public String getInstructions() {
        return instructions;
    }

    /**
     * Returns the serving count.
     *
     * @return the servings
     */
    public int getServings() {
        return servings;
    }

    /**
     * Returns the user notes.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns whether the recipe is in the user's collection.
     *
     * @return true if saved
     */
    public boolean isSaved() {
        return saved;
    }

    /**
     * Returns the ingredient rows, in order.
     *
     * @return a read-only list of ingredient rows
     */
    public List<IngredientDetail> getIngredients() {
        return ingredients;
    }
}
