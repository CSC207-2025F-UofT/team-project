package adapters.outfitSelection.saveOutfitSelection;

import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveOutfitSelectionPresenterTest {
  private final OutfitSelectionViewModel viewModel = new OutfitSelectionViewModel();
  private final SaveOutfitSelectionPresenter presenter =
          new SaveOutfitSelectionPresenter(viewModel);

  @Test
  void successMarksSavedAndClearsEarlierErrors() {
    OutfitSelectionState state = viewModel.getState();
    state.setError("Could not update your collections. Please try again.");
    state.setCreateError("Collection already exists: Summer");
    state.setOutfitCreated(true);

    presenter.prepareSuccessView();

    assertTrue(viewModel.getState().isSaved());
    assertNull(viewModel.getState().getError());
    assertNull(viewModel.getState().getCreateError());
    assertFalse(viewModel.getState().isOutfitCreated());
  }

  @Test
  void failureShowsMessageAndIsNotSaved() {
    presenter.prepareFailView("This item is no longer available.");

    assertFalse(viewModel.getState().isSaved());
    assertEquals("This item is no longer available.", viewModel.getState().getError());
  }

  @Test
  void failureAfterSuccessResetsSaved() {
    presenter.prepareSuccessView();

    presenter.prepareFailView("Could not update your collections. Please try again.");

    assertFalse(viewModel.getState().isSaved());
  }

  @Test
  void eachResultNotifiesView() {
    List<Object> published = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> published.add(event.getNewValue()));

    presenter.prepareSuccessView();
    presenter.prepareFailView("This item is no longer available.");

    assertEquals(2, published.size());
  }
}
