package interface_adapter.view_recipe_details;

/**
 * Something that wants to know when the Recipe Details state changes, such as
 * the details pop-up.
 */
public interface RecipeDetailsViewModelListener {

    /**
     * The Recipe Details state was updated.
     */
    void stateChanged();
}
