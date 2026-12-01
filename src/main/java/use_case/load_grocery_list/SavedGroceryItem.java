package use_case.load_grocery_list;

import java.util.List;

/**
 * One saved grocery item as plain data for the presenter, so the presenter
 * never sees a {@link entity.GroceryItem}. Immutable.
 */
public final class SavedGroceryItem {

  private final String ingredientName;
  private final List<String> measures;
  private final boolean checked;

  /**
   * Creates the item from a copy of the given measures.
   *
   * @param ingredientName the ingredient name
   * @param measures       every measure for the ingredient; must not contain null
   * @param checked        whether the user has checked the item off
   */
  public SavedGroceryItem(String ingredientName, List<String> measures, boolean checked) {
    this.ingredientName = ingredientName;
    this.measures = List.copyOf(measures);
    this.checked = checked;
  }

  /**
   * Returns the ingredient name.
   *
   * @return the ingredient name
   */
  public String getIngredientName() {
    return ingredientName;
  }

  /**
   * Returns the measures in the order they were added.
   *
   * @return a read-only list of measures
   */
  public List<String> getMeasures() {
    return measures;
  }

  /**
   * Returns whether the user has checked the item off.
   *
   * @return true if checked off
   */
  public boolean isChecked() {
    return checked;
  }
}
