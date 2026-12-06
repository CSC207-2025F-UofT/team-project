package view;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.Loggedin.LoggedInController;
import interface_adapter.Loggedin.LoggedinState;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.Loggedin.LoggedinViewModelListener;

/**
 * The View shown once the user has logged in. It lets the user navigate to the other features.
 */
public class LoggedinView extends JPanel implements ActionListener, LoggedinViewModelListener {

    private final LoggedinViewModel loggedinViewModel;

    private final JLabel greetingField = new JLabel();
    private LoggedInController loggedInController = null;
    private final JButton addMood;
    private final JButton addProductivity;
    private final JButton takeTest;
    private final JButton viewGraphs;

    public LoggedinView(LoggedinViewModel loggedinViewModel) {
        this.loggedinViewModel = loggedinViewModel;
        this.loggedinViewModel.addListener(this);


        final JLabel title = new JLabel("Logged In");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        greetingField.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Buttons for Use Case Actions
        final JPanel buttons = new JPanel();
        addMood = new JButton("Add my mood");
        addProductivity = new JButton("Add my productivity rating");
        takeTest = new JButton("Take my daily cognitive test");
        viewGraphs = new JButton("View Graphs");
        buttons.add(addMood);
        buttons.add(addProductivity);
        buttons.add(takeTest);
        buttons.add(viewGraphs);
        addMood.addActionListener(this);
        addProductivity.addActionListener(this);
        takeTest.addActionListener(this);
        viewGraphs.addActionListener(this);


        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(greetingField);
        this.add(buttons);
    }

    /**
     * React to a button click that results in evt.
     * @param evt the ActionEvent to react to
     */
    @Override
        public void actionPerformed(ActionEvent evt) {
            if (evt.getSource().equals(addMood)) {
                loggedInController.switchToMoodInputView();

            } else if (evt.getSource().equals(addProductivity)){
                loggedInController.switchToProductivityInputView();

            } else if (evt.getSource().equals(takeTest)){
                loggedInController.switchToTestSelectionView();
            } else if (evt.getSource().equals(viewGraphs)) {
                loggedInController.switchToUserViewGraphView();
            }
        }

    @Override
    public void stateChanged() {
        final LoggedinState state = loggedinViewModel.getState();
        greetingField.setText(state.getUsername().isEmpty()
                ? "" : "Hello, " + state.getUsername() + " (" + state.getRole() + ")");
    }

    public void setLoggedInController(LoggedInController loggedInController) {
        this.loggedInController = loggedInController;
    }
}
