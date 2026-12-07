package adapters.outfit.addOutfit;

import adapters.outfit.OutfitViewModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AddOutfitPresenterTest {
  private final OutfitViewModel viewModel = new OutfitViewModel();
  private final AddOutfitPresenter presenter = new AddOutfitPresenter(viewModel);

  @Test
  void successClearsEarlierErrorAndNotifiesView() {
    List<Object> published = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> published.add(event.getNewValue()));
    presenter.prepareFailView("Collection already exists: Summer");

    presenter.prepareSuccessView();

    assertNull(viewModel.getState().getError());
    assertEquals(2, published.size());
  }

  @Test
  void failureShowsMessage() {
    presenter.prepareFailView("Collection name cannot be empty");

    assertEquals("Collection name cannot be empty", viewModel.getState().getError());
  }

  @Test
  void failureKeepsTheCollectionList() {
    viewModel.getState().setOutfitNames(Set.of("Saved", "Summer"));

    presenter.prepareFailView("Collection already exists: Summer");

    assertEquals(Set.of("Saved", "Summer"), viewModel.getState().getOutfitNames());
  }
}
