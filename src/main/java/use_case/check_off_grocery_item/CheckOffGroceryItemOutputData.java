package use_case.check_off_grocery_item;

/**
 * The item that was changed and its new checked state. Immutable.
 */
public class CheckOffGroceryItemOutputData {

  private final String ingredientName;
  private final boolean checked;

  /**
   * Creates the output data.
   *
   * @param ingredientName the item's ingredient name, spelled as on the saved list
   * @param checked        the item's checked state after the change
   */
  public CheckOffGroceryItemOutputData(String ingredientName, boolean checked) {
    this.ingredientName = ingredientName;
    this.checked = checked;
  }

  /**
   * Returns the item's ingredient name, spelled as on the saved list.
   *
   * @return the ingredient name
   */
  public String getIngredientName() {
    return ingredientName;
  }

  /**
   * Returns the item's checked state after the change.
   *
   * @return true if the item is checked off
   */
  public boolean isChecked() {
    return checked;
  }
}
