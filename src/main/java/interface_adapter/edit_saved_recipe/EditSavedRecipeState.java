package interface_adapter.edit_saved_recipe;

import java.util.ArrayList;
import java.util.List;

/**
 * The state for the Edit Saved Recipe View Model: the values in the edit form
 * and the message shown after the last save. At most one message is set.
 * The two ingredient lists line up by position: row i is
 * ingredientNames[i] with ingredientMeasures[i].
 */
public class EditSavedRecipeState {

    private String apiId = null;
    private String recipeName = "";
    private String notes = "";
    private int servings = 1;
    private List<String> ingredientNames = new ArrayList<>();
    private List<String> ingredientMeasures = new ArrayList<>();
    private String successMessage = null;
    private String errorMessage = null;

    /**
     * Returns the TheMealDB id of the recipe being edited.
     *
     * @return the apiId, or null if no recipe is loaded
     */
    public String getApiId() {
        return apiId;
    }

    /**
     * Sets the TheMealDB id of the recipe being edited.
     *
     * @param apiId the recipe's apiId
     */
    public void setApiId(String apiId) {
        this.apiId = apiId;
    }

    /**
     * Returns the name of the recipe being edited, shown as the form's title.
     * The name itself cannot be edited.
     *
     * @return the recipe name, or "" if no recipe is loaded
     */
    public String getRecipeName() {
        return recipeName;
    }

    /**
     * Sets the name of the recipe being edited.
     *
     * @param recipeName the recipe name
     */
    public void setRecipeName(String recipeName) {
        this.recipeName = recipeName;
    }

    /**
     * Returns the user notes in the form.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets the user notes in the form.
     *
     * @param notes the notes
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Returns the serving count in the form.
     *
     * @return the servings
     */
    public int getServings() {
        return servings;
    }

    /**
     * Sets the serving count in the form.
     *
     * @param servings the servings
     */
    public void setServings(int servings) {
        this.servings = servings;
    }

    /**
     * Returns the ingredient names in the form, in recipe order.
     *
     * @return the ingredient names
     */
    public List<String> getIngredientNames() {
        return ingredientNames;
    }

    /**
     * Sets the ingredient names in the form, in recipe order.
     *
     * @param ingredientNames the ingredient names
     */
    public void setIngredientNames(List<String> ingredientNames) {
        this.ingredientNames = new ArrayList<>(ingredientNames);
    }

    /**
     * Returns the ingredient measures in the form, in recipe order.
     *
     * @return the ingredient measures
     */
    public List<String> getIngredientMeasures() {
        return ingredientMeasures;
    }

    /**
     * Sets the ingredient measures in the form, in recipe order.
     *
     * @param ingredientMeasures the ingredient measures
     */
    public void setIngredientMeasures(List<String> ingredientMeasures) {
        this.ingredientMeasures = new ArrayList<>(ingredientMeasures);
    }

    /**
     * Returns the message shown after the edit was saved.
     *
     * @return the success message, or null if the last save failed
     */
    public String getSuccessMessage() {
        return successMessage;
    }

    /**
     * Sets the message shown after the edit was saved.
     *
     * @param successMessage the success message, or null to clear it
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    /**
     * Returns the message shown after the edit was rejected.
     *
     * @return the error message, or null if the last save worked
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the message shown after the edit was rejected.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
