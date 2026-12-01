package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.log_contribution.LogContributionController;
import interface_adapter.log_contribution.LogContributionState;
import interface_adapter.log_contribution.LogContributionViewModel;
import interface_adapter.log_contribution.LogContributionViewModelListener;
import interface_adapter.logged_in.LoggedInViewModel;
import java.util.List;
import use_case.log_contribution.LogContributionTripOption;

import javax.swing.*;
import java.awt.*;

/** View for Use Case 2: Log a Savings Contribution */
public class LogContributionView extends JPanel implements LogContributionViewModelListener {

    // Setup
    private static final Color SUCCESS_COLOUR = new Color(27, 127, 55);
    private static final Color ERROR_COLOUR = new Color(198, 40, 40);
    private static final Color BLUE = new Color(0, 121, 255);
    private static final int PADDING = 16;
    private static final int GRID_GAP = 10;

    // variables
    private final LogContributionViewModel logContributionViewModel;
    private LogContributionController logContributionController;
    private ViewManagerModel viewManagerModel;

    private final JLabel headerLabel = new JLabel("Savings");
    private final JLabel statusLabel = new JLabel(" ");
    final JLabel sectionTitle;
    private final JPanel contributionLoggedPanel = new JPanel();

    // text fields
    private final JTextField amountField = new JTextField(10);
    private final JTextField dateField = new JTextField(10);
    private final JTextField myGoalField = new JTextField(10);
    private final JPanel myGoalPanel = labeledField("My goal", myGoalField);

    // button
    private final JButton logCButton = new JButton("Log Contribution");
    private final JButton backButton = new JButton("Back");

    // Labels
    private final JLabel myGoalDisplayLabel = new JLabel(); // displays goal budget after it is logged
    private final JLabel contributionLoggedLabel = new JLabel(); // confirmation message displayed after contribution is logged
    private final JLabel savingsProgressLabel = new JLabel(); // displays how much has been saved towards the goal
    private final JLabel weeksRemainingLabel = new JLabel(); // displays weeks remaining until the trip
    private final JLabel weeklyRequiredLabel = new JLabel(); // displays min amount user needs to save/week to meet their goal
    private final JLabel weeklyPaceLabel = new JLabel(); // displays how much the user has saved per week on avg
    private final JLabel onTrackLabel = new JLabel();
    private final JLabel groupProgressLabel = new JLabel(); // displays the total the group has saved towards the goal

    // Progress bars
    private final JProgressBar personalProgressBar = new JProgressBar(0, 100);
    private final JProgressBar groupProgressBar = new JProgressBar(0, 100);

    // Dropdown menu of trips
    private final JComboBox<LogContributionTripOption> tripDropDown = new JComboBox<>();
    private List<LogContributionTripOption> displayedTrips = List.of();
    private boolean updatingPickers;

    /**
     * Creates the {@link LogContributionView} and registers it as a listener on
     * {@code logContributionViewModel}
     *
     * @param logContributionViewModel the view model observed by this panel
     */
    public LogContributionView(LogContributionViewModel logContributionViewModel) {

        this.logContributionViewModel = logContributionViewModel;
        this.logContributionViewModel.addListener(this);

        personalProgressBar.setForeground(SUCCESS_COLOUR);
        groupProgressBar.setForeground(BLUE);

        // Layout
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        // Header
        final JPanel topBar = new JPanel(new BorderLayout());
        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 15f));
        topBar.add(headerLabel, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        final JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Section title
        sectionTitle = new JLabel("Log a savings contribution");
        sectionTitle.setFont(sectionTitle.getFont().deriveFont(Font.BOLD, 16f));
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(sectionTitle);
        content.add(Box.createVerticalStrut(10));

        // Dropdown trip selection menu
        final JPanel tripSelection = row(labelFor("Select a trip", tripDropDown), tripDropDown);
        tripSelection.setAlignmentX(LEFT_ALIGNMENT);
        content.add(tripSelection);
        content.add(Box.createVerticalStrut(10));

        // Text fields
        final JPanel formGrid = new JPanel(new GridLayout(1, 3, GRID_GAP, GRID_GAP));
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        formGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        formGrid.add(labeledField("Amount", amountField));
        formGrid.add(labeledField("Date (YYYY-MM-DD)", dateField));
        formGrid.add(myGoalPanel);
        content.add(formGrid);
        content.add(Box.createVerticalStrut(12));

        // Button
        final JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionRow.add(logCButton);
        actionRow.add(Box.createHorizontalStrut(5));
        actionRow.add(statusLabel);
        content.add(actionRow);
        content.add(Box.createVerticalStrut(15));

        final JSeparator separator = new JSeparator();
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        content.add(separator);
        content.add(Box.createVerticalStrut(5));

        // Set subtitle fonts
        contributionLoggedLabel.setFont(contributionLoggedLabel.getFont().deriveFont(Font.BOLD, 14f));
        onTrackLabel.setFont(onTrackLabel.getFont().deriveFont(Font.BOLD, 14f));

        // Add components
        contributionLoggedPanel.setLayout(new BoxLayout(contributionLoggedPanel, BoxLayout.Y_AXIS));
        contributionLoggedPanel.add(contributionLoggedLabel);
        contributionLoggedPanel.add(Box.createVerticalStrut(8));
        contributionLoggedPanel.add(myGoalDisplayLabel);
        contributionLoggedPanel.add(savingsProgressLabel);
        contributionLoggedPanel.add(personalProgressBar);
        contributionLoggedPanel.add(weeksRemainingLabel);
        contributionLoggedPanel.add(weeklyRequiredLabel);
        contributionLoggedPanel.add(weeklyPaceLabel);
        contributionLoggedPanel.add(Box.createVerticalStrut(10));
        contributionLoggedPanel.add(onTrackLabel);
        contributionLoggedPanel.add(Box.createVerticalStrut(8));
        contributionLoggedPanel.add(groupProgressLabel);
        contributionLoggedPanel.add(groupProgressBar);

        contributionLoggedPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(contributionLoggedPanel);

        add(content, BorderLayout.CENTER);

        // Action listeners
        logCButton.addActionListener(evt -> {
            final LogContributionTripOption trip = selectedTrip();
            if (trip != null && logContributionController != null) {
                logContributionController.execute(
                        trip.getID(),
                        amountField.getText(),
                        dateField.getText(),
                        myGoalField.getText());
            }
        });

        tripDropDown.addActionListener(evt -> {
            final LogContributionTripOption chosen = selectedTrip();
            if (!updatingPickers && (chosen != null) && (logContributionController != null)) {
                logContributionController.selectTrip(chosen.getID());
            }
        });

        backButton.addActionListener(evt -> {
            if (viewManagerModel != null) {
                viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
                viewManagerModel.notifyViewChanged();
            }
        });
        updateView();

    }

    private static JPanel labeledField(String labelText, Component field) {
        final JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.add(new JLabel(labelText), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    public void setLogContributionController(LogContributionController logContributionController) {
        this.logContributionController = logContributionController;
    }

    public void setViewManagerModel(ViewManagerModel viewManagerModel){
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Changes state and calls update view when a user interacts with the log contribution view
     */
    @Override
    public void stateChanged() {
        final LogContributionState state = logContributionViewModel.getState();

        updatingPickers = true;

        // trips displayed is not a trip the user is a member of
        if (!displayedTrips.equals(state.getTrips())) {
            displayedTrips = state.getTrips();
            tripDropDown.setModel(
                    new DefaultComboBoxModel<>(
                            state.getTrips().toArray(
                                    new LogContributionTripOption[0]
                            )
                    )
            );
        }
        for (int i = 0; i < tripDropDown.getItemCount(); i++) {
            if (tripDropDown.getItemAt(i).getID().equals(state.getTripID())) {
                tripDropDown.setSelectedIndex(i);
                break;
            }
        }
        updatingPickers = false;
        selectTrip();
    }

    /**
     * Creates the updated view before and after a user logs a savings contribution
     */
    public void updateView() {
        final LogContributionState state = logContributionViewModel.getState();
        final String tripName = state.getTripName();
        headerLabel.setText(
                tripName == null || tripName.isBlank() ? "Savings" : "Savings - " + tripName);

        sectionTitle.setText("Log Savings Contribution (in " + state.getHomeCurrency() + ")");

        myGoalPanel.setVisible(!state.isHasSavingsGoal());
        myGoalDisplayLabel.setVisible(state.isHasSavingsGoal());
        statusLabel.setText(state.getStatusMessage());
        contributionLoggedPanel.setVisible(state.isHasSavingsGoal());

        myGoalDisplayLabel.setText("My goal: " + state.getSavingsGoal());

        contributionLoggedLabel.setForeground(SUCCESS_COLOUR);

        if (state.isUserGoalReached()) {
            contributionLoggedLabel.setText("Goal reached!");
        } else {
            contributionLoggedLabel.setText("Contributions Logged");

        }
        savingsProgressLabel.setText("Saved " + state.getTotalSaved() + " of " + state.getSavingsGoal());

        weeksRemainingLabel.setText("Weeks until the trip starts: " + state.getWeeksRemaining());

        if (!state.isGroupGoalReached()) {
            onTrackLabel.setForeground(state.isOnTrack() ? SUCCESS_COLOUR : ERROR_COLOUR);
            onTrackLabel.setText(state.isOnTrack() ? "On track" : "Behind: save more each week to reach your goal");
        } else {
            onTrackLabel.setText("");
        }

        groupProgressLabel.setText("Group: " + state.getGroupSaved() + " of " + state.getGroupGoal());
        personalProgressBar.setValue((int) (Math.min(state.getUserProgress(), 1.0) * 100));
        groupProgressBar.setValue((int) (Math.min(state.getGroupProgress(), 1.0) * 100));

        // Hide weekly information when the goal is reached
        weeklyRequiredLabel.setVisible(!state.isUserGoalReached());
        weeklyPaceLabel.setVisible(!state.isUserGoalReached());

        if (!state.isUserGoalReached()) {
            weeklyRequiredLabel.setText("You need to save " + state.getWeeklyRequired() + " per week from now on");
            weeklyPaceLabel.setText("You have been saving " + state.getWeeklyPace() + " per week so far");
        }

        // Clear fields only when requested by the presenter
        if (state.isClearForm()) {
            amountField.setText("");
            dateField.setText("");
            myGoalField.setText("");
        }

        // Show error or success message
        statusLabel.setForeground(
                state.isError() ? ERROR_COLOUR : SUCCESS_COLOUR
        );

        revalidate();
        repaint();
    }

    /**
     * View when user selects a trip
     */
    private void selectTrip() {
        final LogContributionTripOption trip = selectedTrip();
        final boolean hasTrip = trip != null;
        amountField.setEnabled(hasTrip);
        dateField.setEnabled(hasTrip);
        myGoalField.setEnabled(hasTrip);
        logCButton.setEnabled(hasTrip);
        tripDropDown.setEnabled(hasTrip);

        if (!hasTrip) {
            statusLabel.setText("You don't have any trips yet. Create or join a trip first");
        }
        updateView();
    }

    private LogContributionTripOption selectedTrip() {
        return (LogContributionTripOption) tripDropDown.getSelectedItem();
    }

    public static JLabel labelFor(String text, Component component) {
        final JLabel label = new JLabel(text);
        label.setLabelFor(component);
        return label;
    }

    private static JPanel row(Component... components) {
        final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEADING));
        for (Component component : components) {
            panel.add(component);
        }
        return panel;
    }
}
