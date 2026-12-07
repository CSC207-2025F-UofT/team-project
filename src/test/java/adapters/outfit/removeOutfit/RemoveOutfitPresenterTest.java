package adapters.outfit.removeOutfit;

import adapters.outfit.OutfitViewModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RemoveOutfitPresenterTest {
  private final OutfitViewModel viewModel = new OutfitViewModel();
  private final RemoveOutfitPresenter presenter = new RemoveOutfitPresenter(viewModel);

  @Test
  void successClearsEarlierErrorAndNotifiesView() {
    List<Object> published = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> published.add(event.getNewValue()));
    presenter.prepareFailView("The Saved collection cannot be removed");

    presenter.prepareSuccessView();

    assertNull(viewModel.getState().getError());
    assertEquals(2, published.size());
  }

  @Test
  void failureShowsMessage() {
    presenter.prepareFailView("The Saved collection cannot be removed");

    assertEquals("The Saved collection cannot be removed", viewModel.getState().getError());
  }

  @Test
  void failureKeepsTheCollectionList() {
    viewModel.getState().setOutfitNames(Set.of("Saved", "Work"));

    presenter.prepareFailView("No such collection: Summer");

    assertEquals(Set.of("Saved", "Work"), viewModel.getState().getOutfitNames());
  }
}
