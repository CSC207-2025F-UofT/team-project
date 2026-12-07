package adapters.outfit;

import adapters.browse.ProductCard;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * View state for the My Collections page: the collection names, the collection being shown and its
 * products, and any error.
 */
@Getter
@Setter
public class OutfitState {
  private Set<String> outfitNames = new HashSet<>();    // for getOutfit use case
  private String selectedOutfit;                        // which outfit is being shown, null if the list is showing
  private List<ProductCard> products = new ArrayList<>(); // for getOutfitProducts use case
  private String error;                                 // addOutfit / removeOutfit failures
}
