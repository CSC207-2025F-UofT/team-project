package adapters.outfitSelection.addOutfit;

import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddOutfitSelectionPresenterTest {
  private final OutfitSelectionViewModel viewModel = new OutfitSelectionViewModel();
  private final AddOutfitSelectionPresenter presenter = new AddOutfitSelectionPresenter(viewModel);

  @Test
  void successMarksTheOutfitCreatedAndNotifiesListeners() {
    int[] notifications = {0};
    viewModel.addPropertyChangeListener(event -> notifications[0]++);
    viewModel.getState().setCreateError("old");
    viewModel.getState().setSaved(true);

    presenter.prepareSuccessView();

    OutfitSelectionState state = viewModel.getState();
    assertTrue(state.isOutfitCreated());
    assertNull(state.getCreateError());
    assertNull(state.getError());
    assertFalse(state.isSaved());
    assertEquals(1, notifications[0]);
  }

  @Test
  void failureShowsTheMessageWithoutTouchingTheSaveError() {
    presenter.prepareSuccessView();

    presenter.prepareFailView("Collection already exists: Summer");

    OutfitSelectionState state = viewModel.getState();
    assertFalse(state.isOutfitCreated());
    assertEquals("Collection already exists: Summer", state.getCreateError());
    assertNull(state.getError());
  }
}
