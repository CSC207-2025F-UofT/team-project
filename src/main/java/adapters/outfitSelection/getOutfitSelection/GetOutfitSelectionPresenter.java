package adapters.outfitSelection.getOutfitSelection;

import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import uses.getOutfitSelection.GetOutfitSelectionOutputBoundary;
import uses.getOutfitSelection.GetOutfitSelectionOutputData;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Presenter for the get-outfit-selection use case, which lists the user's collections and which of
 * them hold a given product: turns its results into view state.
 */
public class GetOutfitSelectionPresenter implements GetOutfitSelectionOutputBoundary {
  private final OutfitSelectionViewModel viewModel;

  public GetOutfitSelectionPresenter(OutfitSelectionViewModel viewModel) {
    this.viewModel = viewModel;
  }

  public void prepareSuccessView(GetOutfitSelectionOutputData output) {
    String productID = output.getProductID();
    Map<String, Boolean> ordered = new LinkedHashMap<>();
    Map<String, Boolean> outfits = output.getOutfits();
    if (outfits.containsKey("Saved")) {
      ordered.put("Saved", outfits.get("Saved"));
    }
    outfits.keySet().stream()
            .filter(name -> !name.equals("Saved"))
            .sorted()
            .forEach(name -> ordered.put(name, outfits.get(name)));
    OutfitSelectionState state = viewModel.getState();
    state.setSelection(ordered);
    state.setProductID(productID);
    state.setProductSaved(outfits.containsValue(Boolean.TRUE));
    state.setSaved(false);
    state.setError(null);
    state.setOutfitCreated(false);
    state.setCreateError(null);
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
