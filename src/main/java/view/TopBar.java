package view;

import interface_adapter.add_expense.AddExpenseViewModel;
import interface_adapter.create_trip.CreateTripViewModel;
import interface_adapter.daily_budget.DailyBudgetViewModel;
import interface_adapter.log_contribution.LogContributionViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.trip.TripViewModel;
import interface_adapter.vote.ActivitiesViewModel;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;

/**
 * The navigation bar at the top of the window, like the menu of a website: the logo on the left,
 * one link per screen in the middle, and who is logged in with a Log Out button on the right. The
 * link of the screen being shown is highlighted. The bar only shows and forwards clicks: what a
 * link does is set by the application with {@link #setAction(Item, Runnable)}. On the log in and
 * sign up screens only the logo is shown.
 */
public class TopBar extends JPanel implements LoggedInViewModelListener {

  private static final int HEIGHT = 72;
  private static final int SIDE_PADDING = 24;
  private static final int LOGO_ICON = 26;
  private static final int AVATAR_SIZE = 34;
  private static final int GAP = 6;
  private static final int V_GAP = 17;
  private static final float LOGO_SIZE = 18f;
  private static final float NAME_SIZE = 14f;

  /** The entries of the bar, in the order they are shown. */
  public enum Item {
    /** The home screen. */
    HOME("Home", LoggedInViewModel.VIEW_NAME),
    /** Creating a trip, and the screen of the trip that was created. */
    NEW_TRIP("New Trip", CreateTripViewModel.VIEW_NAME, TripViewModel.VIEW_NAME),
    /** The daily budget of the trip. */
    DAILY_BUDGET("Daily Budget", DailyBudgetViewModel.VIEW_NAME),
    /** Logging an expense. */
    LOG_EXPENSE("Log Expense", AddExpenseViewModel.VIEW_NAME),
    /** Logging a savings contribution. */
    LOG_CONTRIBUTION("Log Contribution", LogContributionViewModel.VIEW_NAME),
    /** Suggesting and voting on activity ideas. */
    ACTIVITIES("Activities", ActivitiesViewModel.VIEW_NAME),
    /** Logging out. It sits on the right and is never highlighted. */
    LOG_OUT("Log Out");

    private final String label;
    private final List<String> viewNames;

    Item(String label, String... viewNames) {
      this.label = label;
      this.viewNames = List.of(viewNames);
    }
  }

  private final LoggedInViewModel loggedInViewModel;
  private final Map<Item, NavLink> links = new EnumMap<>(Item.class);
  private final JLabel avatarLetter = new JLabel("", SwingConstants.CENTER);
  private final JLabel userName = new JLabel(" ");
  private final JPanel menu = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, V_GAP));
  private Runnable changePasswordAction;
  private final JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, GAP * 2, V_GAP));

  /**
   * Builds the bar. Only the logo is shown until a screen after login is shown.
   *
   * @param loggedInViewModel the view model that holds who is logged in
   */
  public TopBar(LoggedInViewModel loggedInViewModel) {
    this.loggedInViewModel = loggedInViewModel;
    loggedInViewModel.addListener(this);

    setLayout(new BorderLayout());
    setOpaque(false);
    setBorder(BorderFactory.createEmptyBorder(0, SIDE_PADDING, 0, SIDE_PADDING));
    setPreferredSize(new Dimension(0, HEIGHT));

    final JLabel logo = new JLabel("Trip Planner & Budgeter",
        new PlaneIcon(LOGO_ICON, Theme.SKY_DARK), SwingConstants.LEFT);
    logo.setIconTextGap(GAP * 2);
    logo.setForeground(Theme.INK);
    logo.setFont(logo.getFont().deriveFont(Font.BOLD, LOGO_SIZE));

    menu.setOpaque(false);
    account.setOpaque(false);
    final JPanel avatar = new RoundedPanel(new BorderLayout(), AVATAR_SIZE, Theme.MINT,
        Theme.CARD, 2);
    avatarLetter.setFont(avatarLetter.getFont().deriveFont(Font.BOLD, NAME_SIZE));
    avatarLetter.setForeground(Theme.INK);
    avatar.add(avatarLetter, BorderLayout.CENTER);
    avatar.setPreferredSize(new Dimension(AVATAR_SIZE, AVATAR_SIZE));
    userName.setFont(userName.getFont().deriveFont(Font.BOLD, NAME_SIZE));
    userName.setForeground(Theme.INK);
    final JPanel profile = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, 0));
    profile.setOpaque(false);
    profile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    profile.setToolTipText("Your profile");
    profile.add(avatar);
    profile.add(userName);
    final JPopupMenu profileMenu = new JPopupMenu();
    final JMenuItem changePassword = new JMenuItem("Change password");
    changePassword.addActionListener(
        evt -> {
          if (changePasswordAction != null) {
            changePasswordAction.run();
          }
        });
    profileMenu.add(changePassword);
    profile.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent event) {
            profileMenu.show(profile, 0, profile.getHeight());
          }
        });
    account.add(profile);

    for (Item item : Item.values()) {
      final NavLink link = new NavLink(item.label, item == Item.LOG_OUT);
      link.setVisible(false);
      links.put(item, link);
      if (item == Item.LOG_OUT) {
        account.add(link);
      } else {
        menu.add(link);
      }
    }
    menu.setVisible(false);
    account.setVisible(false);

    add(logo, BorderLayout.WEST);
    add(menu, BorderLayout.CENTER);
    add(account, BorderLayout.EAST);
  }

  /**
   * Sets what the Change password entry of the profile menu does. The menu opens when the user
   * clicks their name.
   *
   * @param action runs when the user chooses the entry
   */
  public void setChangePasswordAction(Runnable action) {
    this.changePasswordAction = action;
  }

  /**
   * Sets what a link does and shows it. A link without an action stays hidden.
   *
   * @param item the entry
   * @param action runs when the user clicks the link
   */
  public void setAction(Item item, Runnable action) {
    final NavLink link = links.get(item);
    link.addActionListener(evt -> action.run());
    link.setVisible(true);
  }

  /**
   * Shows the links on the screens after login and only the logo on the log in and sign up
   * screens, and highlights the link that belongs to the screen being shown.
   *
   * @param viewName the name of the screen that is now shown
   */
  public void viewChanged(String viewName) {
    final boolean loggedIn = !LoginViewModel.VIEW_NAME.equals(viewName)
        && !SignupViewModel.VIEW_NAME.equals(viewName);
    menu.setVisible(loggedIn);
    account.setVisible(loggedIn);
    for (Map.Entry<Item, NavLink> entry : links.entrySet()) {
      entry.getValue().setSelected(entry.getKey().viewNames.contains(viewName));
    }
    revalidate();
    repaint();
  }

  /** The logged-in state was updated: show who is logged in. */
  @Override
  public void stateChanged() {
    final String name = loggedInViewModel.getState().getUsername();
    userName.setText(name == null || name.isEmpty() ? " " : name);
    avatarLetter.setText(
        name == null || name.isEmpty() ? "" : name.substring(0, 1).toUpperCase());
  }

  /** A password change attempt occurred. The bar has nothing to show for it. */
  @Override
  public void passwordChanged() {
    // Nothing to do: the home screen shows the result.
  }
}
