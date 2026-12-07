package adapters.outfitSelection;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * View state for the outfit picker: which collections hold the product, whether it is saved
 * anywhere, and any error.
 */
@Getter
@Setter
public class OutfitSelectionState {
  private String productID = null;
  private Map<String, Boolean> selection = new LinkedHashMap<>();
  private boolean productSaved = false;         // productID is in at least one outfit
  private boolean saved = false;
  private String error = null;                  // saveOutfitSelection failure, null if none
  private boolean outfitCreated = false;        // addOutfit from the dialog succeeded
  private String createError = null;            // addOutfit from the dialog failed, null if none
}
