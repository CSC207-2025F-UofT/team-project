package uses.getOutfitSelection;

import java.util.Map;

public class GetOutfitSelectionOutputData {
  private Map<String, Boolean> outfits;

  public GetOutfitSelectionOutputData(Map<String, Boolean> outfits) {
    this.outfits = outfits;
  }

  public Map<String, Boolean> getOutfits() {
    return outfits;
  }
}
