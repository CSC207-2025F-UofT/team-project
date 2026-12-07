package use_case.algorithm;

import java.util.List;

/**
 * Output data transfer object carrying generated outfit items from
 * {@link AlgorithmInteractor} to {@link AlgorithmOutputBoundary} upon outfit
 * generation.
 */
public class AlgorithmOutputData {

  /**
   * Lightweight DTO representing a single clothing item in the generated
   * outfit.
   */
  public static final class ItemData {

    /** Clothing item identifier. */
    private final String id;

    /** Display name of the item. */
    private final String name;

    /** Path or URI to the item image. */
    private final String imagePath;

    /**
     * Constructs an {@code ItemData} record.
     *
     * @param itemId        clothing item identifier
     * @param itemName      display name of the item
     * @param itemImagePath path or URI to the item image
     */
    public ItemData(final String itemId,
                    final String itemName,
                    final String itemImagePath) {
      this.id = itemId;
      this.name = itemName;
      this.imagePath = itemImagePath;
    }

    /**
     * Returns the item identifier.
     *
     * @return item id
     */
    public String getId() {
      return id;
    }

    /**
     * Returns the display name of the item.
     *
     * @return item name
     */
    public String getName() {
      return name;
    }

    /**
     * Returns the image path of the item.
     *
     * @return image path
     */
    public String getImagePath() {
      return imagePath;
    }
  }

  /** Generated items in display order. */
  private final List<ItemData> items;

  /** Status or informational message. */
  private final String message;

  /**
   * Constructs an output data payload for the presenter.
   *
   * @param outfitItems   the generated {@link ItemData}, or {@code null} if
   *                      none could be generated
   * @param statusMessage status or informational message (such as fallback/style
   *                      notes)
   */
  public AlgorithmOutputData(final List<ItemData> outfitItems,
                             final String statusMessage) {
    this.items = outfitItems == null
        ? List.of() : List.copyOf(outfitItems);
    this.message = statusMessage;
  }

  /**
   * Returns the generated clothing items.
   *
   * @return an unmodifiable list of {@link ItemData} instances
   */
  public List<ItemData> getItems() {
    return items;
  }

  /**
   * Returns any accompanying status or guidance message.
   *
   * @return the message string
   */
  public String getMessage() {
    return message;
  }
}
