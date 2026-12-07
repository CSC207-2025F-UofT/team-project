package adapters.outfitSelection;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
public class OutfitSelectionState {
  private String productID = null;
  private Map<String, Boolean> selection = new LinkedHashMap<>();
  private boolean saved = false;
  private String error = null;                  // saveOutfitSelection failure, null if none
}
