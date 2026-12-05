package uses.getOutfits;

import java.util.Set;

public class GetOutfitsOutputData {
  private Set<String> outfits;

  public GetOutfitsOutputData(Set<String> outfits) {
    this.outfits = outfits;
  }

  public Set<String> getOutfits() {
    return outfits;
  }
}
