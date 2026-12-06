package view;

import interfaceadapter.ViewNames;
import java.awt.event.KeyEvent;

/**
 * Entries in the sidebar, top to bottom, the screen each one opens, and its keyboard shortcut.
 * The shortcuts are the menu key (Ctrl, or Cmd on a Mac) plus the item's place in the list,
 * 1 to 5. Digits avoid the letters the system or text fields already use, such as Cmd+H,
 * which hides the app on a Mac.
 */
public enum SidebarItem {
  DASHBOARD("Dashboard", ViewNames.DASHBOARD, KeyEvent.VK_1),
  SEARCH("Search", ViewNames.SEARCH, KeyEvent.VK_2),
  PORTFOLIO("Portfolio", ViewNames.PORTFOLIO, KeyEvent.VK_3),
  HISTORY("History", ViewNames.TRADE_HISTORY, KeyEvent.VK_4),
  REALIZED_GAINS("Realized gains", ViewNames.REALIZED_GAINS, KeyEvent.VK_5),
  /** No wireframe yet, so it opens nothing. Log out sits at the bottom of the sidebar. */
  ACCOUNT("Account", null, KeyEvent.VK_UNDEFINED);

  private final String label;
  private final String target;
  private final int shortcutKey;

  SidebarItem(String label, String target, int shortcutKey) {
    this.label = label;
    this.target = target;
    this.shortcutKey = shortcutKey;
  }

  public String label() {
    return label;
  }

  /** The card name this item opens, or null if it has no screen yet. */
  public String target() {
    return target;
  }

  /**
   * The key that opens this item's screen with the menu key (Ctrl, or Cmd on a Mac).
   *
   * @return a {@link KeyEvent} key code, or {@link KeyEvent#VK_UNDEFINED} if it has none
   */
  public int shortcutKey() {
    return shortcutKey;
  }
}
