package use_case.browse_closet;

/**
 * Data for a single closet item passed between the interactor and presenter.
 */
public class ClosetItemData {
  private final String name;
  private final String category;
  private final String color;
  private final String imagePath;

  /**
   * Constructs a ClosetItemData.
   *
   * @param name name of item
   * @param category category of item
   * @param color color of item
   * @param imagePath image path of item
   */
  public ClosetItemData(String name, String category, String color, String imagePath) {
    this.name = name;
    this.category = category;
    this.color = color;
    this.imagePath = imagePath;
  }

  /**
   * Returns the name of the item.
   *
   * @return name of item
   */
  public String getName() {
    return name;
  }
  /**
   * Returns the category of the item.
   *
   *  @return category of item
   */

  public String getCategory() {
    return category;
  }
  /**
   * Returns the color of the item.
   *
   * @return color of item
   */

  public String getColor() {
    return color;
  }
  /**
   * Returns the image path of the item.
   *
   * @return image path of item
   */

  public String getImagePath() {
    return imagePath;
  }
}
