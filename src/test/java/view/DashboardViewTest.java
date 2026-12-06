package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.navigation.NavigationController;
import interfaceadapter.watchlist.WatchlistController;
import interfaceadapter.watchlist.WatchlistState;
import interfaceadapter.watchlist.WatchlistViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class DashboardViewTest {

  private final WatchlistViewModel viewModel = new WatchlistViewModel();
  private final List<String> opened = new ArrayList<>();
  private final List<String> calls = new ArrayList<>();
  private final DashboardView view = new DashboardView(
      new NavigationController(new ViewManagerModel()), viewModel, opened::add, Runnable::run);

  @Test
  void emptyWatchlist_saysSo() {
    assertTrue(view.watchlistEmptyLabel.isVisible());
    assertEquals(List.of(), view.watchlistRowButtons);
  }

  @Test
  void state_withStocks_showsRowsWithPriceAndChange() throws Exception {
    setState(new WatchlistState(List.of(
        new WatchlistState.Row("AAPL", true, 19_000, 150, 0.79),
        new WatchlistState.Row("MSFT", false, 0, 0, 0)), null, null));

    assertFalse(view.watchlistEmptyLabel.isVisible());
    assertEquals(2, view.watchlistRowButtons.size());
    assertEquals(List.of("AAPL", "$190.00", "+0.79%"), labels(view.watchlistRowButtons.get(0)));
    assertEquals(List.of("MSFT", "—", " "), labels(view.watchlistRowButtons.get(1)));
  }

  @Test
  void newPrices_replaceTheOldOnes() throws Exception {
    setState(new WatchlistState(
        List.of(new WatchlistState.Row("AAPL", true, 19_000, 150, 0.79)), null, null));

    setState(new WatchlistState(
        List.of(new WatchlistState.Row("AAPL", true, 18_850, -150, -0.79)), null, null));

    assertEquals(List.of("AAPL", "$188.50", "−0.79%"), labels(view.watchlistRowButtons.get(0)));
  }

  @Test
  void clickRow_opensStockDetailForItsTicker() throws Exception {
    setState(new WatchlistState(
        List.of(new WatchlistState.Row("AAPL", true, 19_000, 0, 0)), null, null));

    SwingUtilities.invokeAndWait(() -> view.watchlistRowButtons.get(0).doClick());

    assertEquals(List.of("AAPL"), opened);
  }

  @Test
  void remove_sendsTheTickerToTheController() {
    view.setWatchlistController(controller());

    view.removeFromWatchlist("AAPL");

    assertEquals(List.of("remove AAPL"), calls);
  }

  @Test
  void deleteOnRow_removesThatStock() throws Exception {
    view.setWatchlistController(controller());
    setState(new WatchlistState(
        List.of(new WatchlistState.Row("AAPL", true, 19_000, 0, 0)), null, null));

    SwingUtilities.invokeAndWait(() -> {
      JButton row = view.watchlistRowButtons.get(0);
      Keys.press(row, JComponent.WHEN_FOCUSED, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
      Keys.press(row, JComponent.WHEN_FOCUSED,
          KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0));
    });

    assertEquals(List.of("remove AAPL", "remove AAPL"), calls);
  }

  @Test
  void eachRow_hasItsRemoveMenu_soShiftF10OpensIt() throws Exception {
    setState(new WatchlistState(
        List.of(new WatchlistState.Row("AAPL", true, 19_000, 0, 0)), null, null));

    JPopupMenu menu = view.watchlistRowButtons.get(0).getComponentPopupMenu();

    assertEquals("Remove AAPL from watchlist", ((JMenuItem) menu.getComponent(0)).getText());
  }

  @Test
  void refresh_loadsTheList() {
    view.setWatchlistController(controller());

    view.refreshWatchlist();

    assertEquals(List.of("list"), calls);
  }

  @Test
  void refresh_noControllerYet_doesNothing() {
    view.refreshWatchlist();

    assertEquals(List.of(), calls);
  }

  @Test
  void error_isShownAboveTheList() throws Exception {
    setState(new WatchlistState(List.of(), null, "AAPL is already on your watchlist"));

    assertEquals("! AAPL is already on your watchlist", view.watchlistMessageLabel.getText());
  }

  private WatchlistController controller() {
    return new WatchlistController(
        input -> calls.add("add " + input.ticker()),
        input -> calls.add("remove " + input.ticker()),
        () -> calls.add("list"));
  }

  private void setState(WatchlistState state) throws Exception {
    SwingUtilities.invokeAndWait(() -> viewModel.setState(state));
  }

  private static List<String> labels(Component root) {
    List<String> found = new ArrayList<>();
    if (root instanceof JLabel label) {
      found.add(label.getText());
    }
    if (root instanceof Container container) {
      for (Component child : container.getComponents()) {
        found.addAll(labels(child));
      }
    }
    return found;
  }
}
