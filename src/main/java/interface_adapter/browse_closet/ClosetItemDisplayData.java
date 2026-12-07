package interface_adapter.browse_closet;

/**
 * Display data for a single closet item shown in the view.
 */
public class ClosetItemDisplayData {
  private final String name;
  private final String category;
  private final String color;
  private final String imagePath;
  /**
   * Constructs a ClosetItemDisplayData.
   */

  public ClosetItemDisplayData(String name, String category, String color, String imagePath) {
    this.name = name;
    this.category = category;
    this.color = color;
    this.imagePath = imagePath;
  }

  public String getName() {
    return name;
  }

  public String getCategory() {
    return category;
  }

  public String getColor() {
    return color;
  }

  public String getImagePath() {
    return imagePath;
  }
}
