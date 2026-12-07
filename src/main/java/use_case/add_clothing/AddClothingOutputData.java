package use_case.add_clothing;

/**
 * The result of a successful "add clothing" request.
 * Passed from AddClothingInteractor to AddClothingPresenter, only when the save works.
 */
public class AddClothingOutputData {
  private final String itemId;
  private final String itemName;
  private final String imagePath;

  /**
   * Creates the result of a successful save.
   *
   * @param itemId    the new item's id, e.g. "c001"
   * @param itemName  the item's name
   * @param imagePath where its picture was saved
   */
  public AddClothingOutputData(String itemId, String itemName, String imagePath) {
    this.itemId = itemId; // new id, e.g. "c001
    this.itemName = itemName; // where its picture was saved
    this.imagePath = imagePath; // where its picture was saved
  }

  public String getItemId() {
    return itemId;
  }

  public String getItemName() {
    return itemName;
  }

  public String getImagePath() {
    return imagePath;
  }
}
