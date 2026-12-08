package uses.removeOutfit;

/**
 * The request passed to the remove-outfit use case, which deletes one of the user's collections.
 */
public class RemoveOutfitInputData {
  private final String outfitName;

  public RemoveOutfitInputData(String outfitName) {
    this.outfitName = outfitName;
  }

  public String getOutfitName() {
    return outfitName;
  }
}
