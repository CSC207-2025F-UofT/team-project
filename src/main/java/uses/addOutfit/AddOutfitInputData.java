package uses.addOutfit;

/**
 * The request passed to the add-outfit use case, which creates a new, empty collection for the
 * user.
 */
public class AddOutfitInputData {
  private final String outfitName;

  public AddOutfitInputData(String outfitName) {
    this.outfitName = outfitName;
  }

  public String getOutfitName() {
    return outfitName;
  }
}
