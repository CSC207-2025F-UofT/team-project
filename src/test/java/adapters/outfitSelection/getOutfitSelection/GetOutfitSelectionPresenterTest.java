package adapters.outfitSelection.getOutfitSelection;

import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import org.junit.jupiter.api.Test;
import uses.getOutfitSelection.GetOutfitSelectionOutputData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetOutfitSelectionPresenterTest {
  private final OutfitSelectionViewModel viewModel = new OutfitSelectionViewModel();
  private final GetOutfitSelectionPresenter presenter = new GetOutfitSelectionPresenter(viewModel);

  @Test
  void productInSavedIsMarkedSaved() {
    presenter.prepareSuccessView(new GetOutfitSelectionOutputData(
            outfits("Saved", true, "Summer", false), "p1"));

    assertTrue(viewModel.getState().isProductSaved());
    assertEquals("p1", viewModel.getState().getProductID());
  }

  @Test
  void productOnlyInAnotherOutfitIsMarkedSaved() {
    presenter.prepareSuccessView(new GetOutfitSelectionOutputData(
            outfits("Saved", false, "Summer", true), "p1"));

    assertTrue(viewModel.getState().isProductSaved());
  }

  @Test
  void productInNoOutfitIsNotMarkedSaved() {
    presenter.prepareSuccessView(new GetOutfitSelectionOutputData(
            outfits("Saved", false, "Summer", false), "p1"));

    assertFalse(viewModel.getState().isProductSaved());
  }

  @Test
  void savedComesFirstThenOtherOutfitsByName() {
    presenter.prepareSuccessView(new GetOutfitSelectionOutputData(
            outfits("Winter", false, "Saved", false, "Autumn", true), "p1"));

    assertEquals(Arrays.asList("Saved", "Autumn", "Winter"),
            new ArrayList<>(viewModel.getState().getSelection().keySet()));
  }

  @Test
  void loadingClearsEarlierResultsAndNotifiesListeners() {
    int[] notifications = {0};
    viewModel.addPropertyChangeListener(event -> notifications[0]++);
    OutfitSelectionState state = viewModel.getState();
    state.setSaved(true);
    state.setError("old");
    state.setOutfitCreated(true);
    state.setCreateError("old");

    presenter.prepareSuccessView(new GetOutfitSelectionOutputData(outfits("Saved", false), "p1"));

    assertFalse(state.isSaved());
    assertNull(state.getError());
    assertFalse(state.isOutfitCreated());
    assertNull(state.getCreateError());
    assertEquals(1, notifications[0]);
  }

  private static Map<String, Boolean> outfits(Object... namesAndValues) {
    Map<String, Boolean> outfits = new HashMap<>();
    for (int index = 0; index < namesAndValues.length; index += 2) {
      outfits.put((String) namesAndValues[index], (Boolean) namesAndValues[index + 1]);
    }
    return outfits;
  }
}
