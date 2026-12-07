package adapters.outfit.getOutfitProducts;

import adapters.browse.ProductCard;
import adapters.outfit.OutfitViewModel;
import org.junit.jupiter.api.Test;
import uses.browse.ProductSummary;
import uses.getOutfitProducts.GetOutfitProductsOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetOutfitProductsPresenterTest {
  private final OutfitViewModel viewModel = new OutfitViewModel();
  private final GetOutfitProductsPresenter presenter = new GetOutfitProductsPresenter(viewModel);

  @Test
  void successTurnsProductsIntoCardsInOrder() {
    presenter.prepareSuccessView(new GetOutfitProductsOutputData(List.of(
            new ProductSummary("p1", "Linen shirt", "shirt.jpg", List.of("shirt.jpg", "back.jpg")),
            new ProductSummary("p2", "Shorts", "shorts.jpg")), "Summer"));

    List<ProductCard> cards = viewModel.getState().getProducts();
    assertEquals(2, cards.size());
    assertEquals("p1", cards.get(0).getId());
    assertEquals("Linen shirt", cards.get(0).getTitle());
    assertEquals("shirt.jpg", cards.get(0).getImageUrl());
    assertEquals(List.of("shirt.jpg", "back.jpg"), cards.get(0).getImageUrls());
    assertEquals("p2", cards.get(1).getId());
  }

  @Test
  void successOpensTheChosenCollectionAndClearsErrors() {
    viewModel.getState().setError("No such collection: Winter");

    presenter.prepareSuccessView(new GetOutfitProductsOutputData(List.of(), "Summer"));

    assertEquals("Summer", viewModel.getState().getSelectedOutfit());
    assertNull(viewModel.getState().getError());
  }

  @Test
  void emptyCollectionShowsNoCards() {
    presenter.prepareSuccessView(new GetOutfitProductsOutputData(List.of(), "Work"));

    assertTrue(viewModel.getState().getProducts().isEmpty());
  }

  @Test
  void successNotifiesView() {
    List<Object> published = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> published.add(event.getNewValue()));

    presenter.prepareSuccessView(new GetOutfitProductsOutputData(List.of(), "Saved"));

    assertEquals(1, published.size());
  }
}
