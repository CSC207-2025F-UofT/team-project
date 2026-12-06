package adapters.outfit;

import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class OutfitState {
  private Set<String> outfitNames = new HashSet<>();    // for getOutfit use case
  private String selectedOutfit;                        // which outfit is being shown, null if the list is showing
  private Set<String> productIDs = new HashSet<>();     // for getOutfitProducts use case
  private String error;                                 // addOutfit / removeOutfit failures


}
