package use_case.check_off_grocery_item;

/**
 * Which grocery item to change and whether it should be checked off.
 * Immutable.
 */
public class CheckOffGroceryItemInputData {

  private final String ingredientName;
  private final boolean checked;

  /**
   * Creates the input data.
   *
   * @param ingredientName the item's ingredient name, as shown on the list
   * @param checked        true to mark the item as bought, false to unmark it
   */
  public CheckOffGroceryItemInputData(String ingredientName, boolean checked) {
    this.ingredientName = ingredientName;
    this.checked = checked;
  }

  /**
   * Returns the item's ingredient name.
   *
   * @return the ingredient name
   */
  public String getIngredientName() {
    return ingredientName;
  }

  /**
   * Returns whether the item should be checked off.
   *
   * @return true to mark as bought
   */
  public boolean isChecked() {
    return checked;
  }
}
