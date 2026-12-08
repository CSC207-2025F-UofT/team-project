package uses.getOutfits;

import java.util.Set;

/**
 * The result of a successful run of the get-outfits use case, which lists the user's collections.
 */
public class GetOutfitsOutputData {
  private final Set<String> outfits;

  public GetOutfitsOutputData(Set<String> outfits) {
    this.outfits = outfits;
  }

  public Set<String> getOutfits() {
    return outfits;
  }
}
