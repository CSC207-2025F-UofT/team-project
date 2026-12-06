package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import interfaceadapter.LoggedInViewModel;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.ViewNames;
import interfaceadapter.navigation.NavigationController;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SidebarTest {

  private LoggedInViewModel loggedIn;
  private AtomicInteger logouts;
  private Sidebar sidebar;

  @BeforeEach
  void setUp() {
    loggedIn = new LoggedInViewModel();
    logouts = new AtomicInteger();
    sidebar = new Sidebar(SidebarItem.DASHBOARD,
        new NavigationController(new ViewManagerModel()), loggedIn, logouts::incrementAndGet,
        () -> { });
  }

  @Test
  void userLogsIn_shown_displaysTheirName() throws Exception {
    // Action
    loggedIn.setState("alice");
    flushSwingThread();

    // Assertion
    assertEquals("alice", sidebar.usernameLabel.getText());
  }

  @Test
  void userLogsOut_shown_removesTheirName() throws Exception {
    // Inputs
    loggedIn.setState("alice");

    // Action
    loggedIn.clearUserData();
    flushSwingThread();

    // Assertion
    assertEquals(" ", sidebar.usernameLabel.getText());
  }

  @Test
  void userAlreadyLoggedIn_newSidebar_showsTheirName() {
    // Inputs
    loggedIn.setState("bob");

    // Action
    Sidebar later = new Sidebar(SidebarItem.SEARCH,
        new NavigationController(new ViewManagerModel()), loggedIn, () -> { }, () -> { });

    // Assertion
    assertEquals("bob", later.usernameLabel.getText());
  }

  @Test
  void logOut_clicked_runsLogOutOnce() {
    // Action
    sidebar.logoutButton.doClick();

    // Assertion
    assertEquals(1, logouts.get());
  }

  @Test
  void constructor_nullUserOrLogOut_throws() {
    // Inputs
    NavigationController navigation = new NavigationController(new ViewManagerModel());

    // Action / Assertion
    assertThrows(NullPointerException.class,
        () -> new Sidebar(SidebarItem.DASHBOARD, navigation, null, () -> { }, () -> { }));
    assertThrows(NullPointerException.class,
        () -> new Sidebar(SidebarItem.DASHBOARD, navigation, loggedIn, null, () -> { }));
    assertThrows(NullPointerException.class,
        () -> new Sidebar(SidebarItem.DASHBOARD, navigation, loggedIn, () -> { }, null));
  }

  @Test
  void shortcuts_openEachScreenAndNewTrade() {
    // Inputs
    ViewManagerModel screens = new ViewManagerModel();
    AtomicInteger newTrades = new AtomicInteger();
    Sidebar withShortcuts = new Sidebar(SidebarItem.DASHBOARD, new NavigationController(screens),
        loggedIn, () -> { }, newTrades::incrementAndGet);
    List<String> opened = new ArrayList<>();

    // Action: Ctrl (or Cmd) plus 1 to 5, then T
    for (SidebarItem item : SidebarItem.values()) {
      if (item.target() != null) {
        Keys.press(withShortcuts, JComponent.WHEN_IN_FOCUSED_WINDOW,
            Shortcuts.of(item.shortcutKey()));
        opened.add(screens.getState());
      }
    }
    Keys.press(withShortcuts, JComponent.WHEN_IN_FOCUSED_WINDOW,
        Sidebar.TRADE_TICKET_SHORTCUT);

    // Assertion
    assertEquals(List.of(ViewNames.DASHBOARD, ViewNames.SEARCH, ViewNames.PORTFOLIO,
        ViewNames.TRADE_HISTORY, ViewNames.REALIZED_GAINS), opened);
    assertEquals(1, newTrades.get());
  }

  @Test
  void menuButtons_showTheirShortcutInTheTooltip() {
    // Action
    JButton portfolio = allButtons(sidebar).stream()
        .filter(b -> "Portfolio".equals(b.getText())).findFirst().orElseThrow();

    // Assertion
    assertEquals("Portfolio (" + Shortcuts.describe(Shortcuts.of(KeyEvent.VK_3)) + ")",
        portfolio.getToolTipText());
  }

  private static List<JButton> allButtons(Container root) {
    List<JButton> found = new ArrayList<>();
    for (Component c : root.getComponents()) {
      if (c instanceof JButton b) {
        found.add(b);
      }
      if (c instanceof Container inner) {
        found.addAll(allButtons(inner));
      }
    }
    return found;
  }

  private static void flushSwingThread() throws Exception {
    SwingUtilities.invokeAndWait(() -> { });
  }
}
