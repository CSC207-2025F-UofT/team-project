package interface_adapter.grocery_list;

/**
 * One line of the grocery list as the view needs to see it: the ingredient
 * name, its measures as one string, such as "1, 2 slices", and whether it is
 * checked off. Immutable.
 */
public class GroceryListItem {

  private final String ingredientName;
  private final String measures;
  private final boolean checked;

  /**
   * Creates one unchecked line of the grocery list.
   *
   * @param ingredientName the ingredient name
   * @param measures       every measure for the ingredient, joined into one
   *                       string; empty when there are none
   */
  public GroceryListItem(String ingredientName, String measures) {
    this(ingredientName, measures, false);
  }

  /**
   * Creates one line of the grocery list.
   *
   * @param ingredientName the ingredient name
   * @param measures       every measure for the ingredient, joined into one
   *                       string; empty when there are none
   * @param checked        whether the item is checked off as bought
   */
  public GroceryListItem(String ingredientName, String measures, boolean checked) {
    this.ingredientName = ingredientName;
    this.measures = measures;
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
   * Returns every measure for the ingredient as one string.
   *
   * @return the measures, such as "1, 2 slices", or an empty string
   */
  public String getMeasures() {
    return measures;
  }

  /**
   * Returns whether the item is checked off as bought.
   *
   * @return true if checked off
   */
  public boolean isChecked() {
    return checked;
  }
}
