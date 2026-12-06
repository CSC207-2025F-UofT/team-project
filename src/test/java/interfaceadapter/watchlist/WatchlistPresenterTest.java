package interfaceadapter.watchlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Money;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.watchlist.WatchlistItem;
import usecase.watchlist.WatchlistOutputData;

class WatchlistPresenterTest {

  private final WatchlistViewModel viewModel = new WatchlistViewModel();
  private final WatchlistPresenter presenter = new WatchlistPresenter(viewModel);

  @Test
  void success_pricedItem_showsCents() {
    presenter.prepareSuccessView(new WatchlistOutputData(List.of(new WatchlistItem("AAPL",
        Money.of("190.00"), Money.of("-1.50"), new BigDecimal("-0.78"))), "Added"));

    assertEquals(new WatchlistState(
            List.of(new WatchlistState.Row("AAPL", true, 19_000, -150, -0.78)), "Added", null),
        viewModel.getState());
  }

  @Test
  void success_unpricedItem_showsItWithoutPrice() {
    presenter.prepareSuccessView(new WatchlistOutputData(
        List.of(new WatchlistItem("AAPL", null, null, null)), null));

    assertFalse(viewModel.getState().rows().get(0).priced());
  }

  @Test
  void success_refreshAfterAdd_keepsTheMessageAndUpdatesThePrice() {
    presenter.prepareSuccessView(new WatchlistOutputData(List.of(new WatchlistItem("AAPL",
        Money.of("190.00"), Money.ZERO, BigDecimal.ZERO)), "Added AAPL to your watchlist"));

    presenter.prepareSuccessView(new WatchlistOutputData(List.of(new WatchlistItem("AAPL",
        Money.of("191.00"), Money.of("1.00"), new BigDecimal("0.53"))), null));

    assertEquals("Added AAPL to your watchlist", viewModel.getState().message());
    assertEquals(19_100, viewModel.getState().rows().get(0).priceCents());
  }

  @Test
  void fail_keepsTheRowsAndShowsTheError() {
    presenter.prepareSuccessView(new WatchlistOutputData(
        List.of(new WatchlistItem("AAPL", null, null, null)), null));

    presenter.prepareFailView("AAPL is already on your watchlist");

    assertEquals("AAPL is already on your watchlist", viewModel.getState().error());
    assertTrue(viewModel.getState().contains("aapl"));
  }

  @Test
  void clearUserData_emptiesTheList() {
    presenter.prepareFailView("x");

    viewModel.clearUserData();

    assertEquals(WatchlistState.EMPTY, viewModel.getState());
  }
}
