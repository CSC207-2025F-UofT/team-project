package adapters.outfit.getOutfits;

import adapters.outfit.OutfitViewModel;
import org.junit.jupiter.api.Test;
import uses.getOutfits.GetOutfitsOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetOutfitsPresenterTest {
  private final OutfitViewModel viewModel = new OutfitViewModel();
  private final GetOutfitsPresenter presenter = new GetOutfitsPresenter(viewModel);

  @Test
  void successShowsTheCollectionNames() {
    presenter.prepareSuccessView(new GetOutfitsOutputData(Set.of("Saved", "Summer", "Work")));

    assertEquals(Set.of("Saved", "Summer", "Work"), viewModel.getState().getOutfitNames());
  }

  @Test
  void successGoesBackToTheListAndClearsErrors() {
    viewModel.getState().setSelectedOutfit("Summer");
    viewModel.getState().setError("No such collection: Winter");

    presenter.prepareSuccessView(new GetOutfitsOutputData(Set.of("Saved")));

    assertNull(viewModel.getState().getSelectedOutfit());
    assertNull(viewModel.getState().getError());
  }

  @Test
  void emptyListIsShownAsEmpty() {
    presenter.prepareSuccessView(new GetOutfitsOutputData(Set.of()));

    assertTrue(viewModel.getState().getOutfitNames().isEmpty());
  }

  @Test
  void successNotifiesView() {
    List<Object> published = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> published.add(event.getNewValue()));

    presenter.prepareSuccessView(new GetOutfitsOutputData(Set.of("Saved")));

    assertEquals(1, published.size());
  }
}
