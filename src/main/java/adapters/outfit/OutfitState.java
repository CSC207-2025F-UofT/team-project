package adapters.outfit;

import adapters.browse.ProductCard;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class OutfitState {
  private Set<String> outfitNames = new HashSet<>();    // for getOutfit use case
  private String selectedOutfit;                        // which outfit is being shown, null if the list is showing
  private List<ProductCard> products = new ArrayList<>(); // for getOutfitProducts use case
  private String error;                                 // addOutfit / removeOutfit failures
}
