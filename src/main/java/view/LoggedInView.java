package view;

import interface_adapter.logged_in.ChangePasswordController;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The home screen for when the user is logged into the program. Moving around the program is done
 * with the {@link TopBar}; this screen welcomes the user like the front page of a website. The
 * password is changed from the profile menu of the bar, which opens a small dialog made here.
 */
public class LoggedInView extends JPanel implements LoggedInViewModelListener {

  private static final int PADDING = 24;
  private static final int START_WIDTH = 190;
  private static final int START_HEIGHT = 48;
  private static final int FEATURES_WIDTH = 900;
  private static final int FEATURES_HEIGHT = 120;
  private static final int TEXT_WIDTH = 190;
  private static final float SECTION_SIZE = 16f;
  private static final int CARD_ARC = 20;
  private static final int FIELD_COLUMNS = 15;

  private final LoggedInViewModel loggedInViewModel;
  private ChangePasswordController changePasswordController;

  private final HeroHeader hero =
      new HeroHeader(
          "Your trips, budgets and ideas in one place",
          "Welcome back",
          "Plan a trip, keep the budget on track and vote on what to do together.");
  private Runnable startPlanningAction;

  /**
   * Builds the home screen.
   *
   * @param loggedInViewModel the view model that holds who is logged in
   */
  public LoggedInView(LoggedInViewModel loggedInViewModel) {
    this.loggedInViewModel = loggedInViewModel;
    this.loggedInViewModel.addListener(this);

    final JButton startPlanning = new JButton("Start Planning");
    Theme.accent(startPlanning);
    startPlanning.addActionListener(
        evt -> {
          if (startPlanningAction != null) {
            startPlanningAction.run();
          }
        });
    final JPanel startHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    startHolder.setOpaque(false);
    startHolder.add(startPlanning);
    startHolder.setAlignmentX(Component.CENTER_ALIGNMENT);
    startHolder.setMaximumSize(new Dimension(Integer.MAX_VALUE, START_HEIGHT));
    startPlanning.setPreferredSize(new Dimension(START_WIDTH, START_HEIGHT));

    setOpaque(false);
    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    add(Box.createVerticalGlue());
    add(hero);
    add(Box.createVerticalStrut(PADDING / 2));
    add(startHolder);
    add(Box.createVerticalStrut(PADDING * 2));
    add(buildFeatures());
    add(Box.createVerticalGlue());
  }

  /**
   * Sets what the big Start Planning button does.
   *
   * @param action runs when the user clicks the button
   */
  public void setStartPlanningAction(Runnable action) {
    this.startPlanningAction = action;
  }

  private JPanel buildFeatures() {
    final JPanel row = new JPanel(new GridLayout(1, 3, PADDING / 2 + 4, 0));
    row.setOpaque(false);
    row.add(featureCard("Plan", "Create a trip with its dates, destination and members."));
    row.add(featureCard("Budget", "See the daily budget and log every expense and saving."));
    row.add(featureCard("Vote", "Suggest activity ideas and vote on them, day by day."));
    row.setAlignmentX(Component.CENTER_ALIGNMENT);
    row.setMaximumSize(new Dimension(FEATURES_WIDTH, FEATURES_HEIGHT));
    return row;
  }

  private static JPanel featureCard(String title, String text) {
    final JPanel card = new RoundedPanel(new BorderLayout(0, 6), CARD_ARC, Theme.CARD,
        Theme.MIST, 1);
    card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
    final JLabel name = new JLabel(title);
    Theme.heading(name, SECTION_SIZE);
    final JLabel body =
        new JLabel("<html><div style='width:" + TEXT_WIDTH + "px'>" + text + "</div></html>");
    card.add(name, BorderLayout.NORTH);
    card.add(body, BorderLayout.CENTER);
    return card;
  }

  /** Asks for a new password in a small dialog and changes it when the user confirms. */
  public void showChangePasswordDialog() {
    final JTextField passwordInputField = new JTextField(FIELD_COLUMNS);
    final JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    form.add(new JLabel("New password"));
    form.add(passwordInputField);
    final int choice =
        JOptionPane.showConfirmDialog(
            this, form, "Change password", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
    if (choice == JOptionPane.OK_OPTION) {
      final LoggedInState currentState = loggedInViewModel.getState();
      currentState.setPassword(passwordInputField.getText());
      loggedInViewModel.setState(currentState);
      changePasswordController.execute(currentState.getUsername(), currentState.getPassword());
    }
  }

  /**
   * Sets the controller that changes the password.
   *
   * @param changePasswordController the controller
   */
  public void setChangePasswordController(ChangePasswordController changePasswordController) {
    this.changePasswordController = changePasswordController;
  }

  /**
   * Sets the callback invoked when the user clicks the Log Contribution button
   *
   * @param onOpenLogContribution the navigation callback
   */
  public void setOnOpenLogContribution(Runnable onOpenLogContribution) {
    this.onOpenLogContribution = onOpenLogContribution;
  }

  /**
   * Sets the callback invoked when the user clicks the Log Expense button.
   *
   * @param onOpenLogExpense the navigation callback
   */
  public void setOnOpenLogExpense(Runnable onOpenLogExpense) {
    this.onOpenLogExpense = onOpenLogExpense;
  }

  /** The logged-in state was updated. */
  @Override
  public void stateChanged() {
    final LoggedInState state = loggedInViewModel.getState();
    hero.setTitle("Welcome back, " + state.getUsername());
  }

  /** A password change attempt occurred. */
  @Override
  public void passwordChanged() {
    final LoggedInState state = loggedInViewModel.getState();
    if (state.getPasswordError() == null) {
      JOptionPane.showMessageDialog(this, "password updated for " + state.getUsername());
    } else {
      JOptionPane.showMessageDialog(this, state.getPasswordError());
    }
  }
}
