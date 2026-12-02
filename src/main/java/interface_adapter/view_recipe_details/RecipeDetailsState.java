package interface_adapter.view_recipe_details;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The state for the Recipe Details View Model: what the details pop-up shows,
 * or why it could not be loaded. Ingredients are ready-to-show lines, such as
 * "3/4 cup Soy Sauce".
 */
public class RecipeDetailsState {

    private String name = "";
    private String category = "";
    private String imageUrl = "";
    private String instructions = "";
    private int servings = 1;
    private String notes = "";
    private boolean saved = false;
    private List<String> ingredientLines = new ArrayList<>();
    private String errorMessage = null;

    /**
     * Returns the recipe name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the recipe name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the recipe category.
     *
     * @return the category, such as "Chicken"
     */
    public String getCategory() {
        return category;
    }

    /**
     * Sets the recipe category.
     *
     * @param category the category
     */
    public void setCategory(String category) {
        this.category = category;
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
     * Sets the link to the recipe's picture.
     *
     * @param imageUrl the image URL
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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
     * Sets the cooking steps.
     *
     * @param instructions the instructions
     */
    public void setInstructions(String instructions) {
        this.instructions = instructions;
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
     * Sets the serving count.
     *
     * @param servings the servings
     */
    public void setServings(int servings) {
        this.servings = servings;
    }

    /**
     * Returns the user notes. Only meaningful when the recipe is saved.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets the user notes.
     *
     * @param notes the notes
     */
    public void setNotes(String notes) {
        this.notes = notes;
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
     * Sets whether the recipe is in the user's collection.
     *
     * @param saved true if saved
     */
    public void setSaved(boolean saved) {
        this.saved = saved;
    }

    /**
     * Returns the ingredient lines, in recipe order.
     *
     * @return a read-only view of the ingredient lines, such as "3/4 cup Soy Sauce"
     */
    public List<String> getIngredientLines() {
        return Collections.unmodifiableList(ingredientLines);
    }

    /**
     * Sets the ingredient lines, in recipe order.
     *
     * @param ingredientLines the ingredient lines
     */
    public void setIngredientLines(List<String> ingredientLines) {
        this.ingredientLines = new ArrayList<>(ingredientLines);
    }

    /**
     * Returns why the details could not be loaded.
     *
     * @return the error message, or null if the last load worked
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets why the details could not be loaded.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
