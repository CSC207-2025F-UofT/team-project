package view;

import interface_adapter.AttentionTest.AttentionTestController;
import interface_adapter.AttentionTest.AttentionTestState;
import interface_adapter.AttentionTest.AttentionTestViewModel;
import interface_adapter.AttentionTest.AttentionTestViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * First view for the Attention Test Use Case.
 */

public class AttentionTestView extends JPanel implements ActionListener, AttentionTestViewModelListener {

    private final AttentionTestViewModel attentionTestViewModel;
    private AttentionTestController attentionTestController = null;
    private final JButton[] craters = new JButton[16];
    private final JLabel missedTargetLabel;
    private final JLabel wrongTargetLabel;
    private final JLabel correctTargetLabel;

    private boolean testStarted = false;

    public AttentionTestView(AttentionTestViewModel attentionTestViewModel) {

        this.attentionTestViewModel = attentionTestViewModel;
        this.attentionTestViewModel.addListener(this);

        // Main panel layout
        setLayout(new BorderLayout(10, 10));

        // Header panel containing title and score
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

        // title
        JLabel title = new JLabel("Whack an Alien 👽 not a 🐱 by clicking", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setPreferredSize(new Dimension(getWidth(), 45));

        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(title);

        // Score display
        JPanel scorePanel = new JPanel(new GridLayout(1, 3, 3, 3));

        correctTargetLabel = new JLabel("Correct: 0", SwingConstants.CENTER);
        wrongTargetLabel = new JLabel("Wrong: 0", SwingConstants.CENTER);
        missedTargetLabel = new JLabel("Missed: 0", SwingConstants.CENTER);

        scorePanel.add(correctTargetLabel);
        scorePanel.add(wrongTargetLabel);
        scorePanel.add(missedTargetLabel);
        headerPanel.add(scorePanel);

        // Add header to main panel
        add(headerPanel, BorderLayout.NORTH);

        // Separate panel for the crater grid
        JPanel gameGridPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        // creating the game grid
        for (int i = 0; i < 16; i++) {
            // creating the grid of the attention test game
            JButton crater = new JButton("🕳️");
            craters[i] = crater;

            final int slot = i;

            crater.addActionListener(e -> {
                handleCraterClick(slot);
            });

            gameGridPanel.add(crater);
        }

        add(gameGridPanel, BorderLayout.CENTER);
    }

    private void startAttentionTest() {
        if (!testStarted && attentionTestController != null) {

            testStarted = true;

            String username = attentionTestViewModel.getState().getUsername();
            attentionTestController.userStartsAttentionTest(username);
        }
    }

    @Override
    public void stateChanged() {

        // Start Attention Test if not already
        startAttentionTest();

        AttentionTestState state = attentionTestViewModel.getState();

        // Update scores
        correctTargetLabel.setText("Correct: " + state.getScore());

        wrongTargetLabel.setText("Wrong: " + state.getFalseTargets());

        missedTargetLabel.setText("Missed: " + state.getMissedTargets());

        // Reset craters
        for (JButton crater : craters) {
            crater.setText("🕳️");
            crater.setFont(crater.getFont().deriveFont(35.0f));
        }

        // Display the current object
        if (state.isTargetVisible()) {

            int slot = state.getActiveSlot();

            if (slot >= 0 && slot < craters.length) {

                if (state.isTarget()) {
                    craters[slot].setText("👽");
                    craters[slot].setFont(craters[slot].getFont().deriveFont(35.0f));
                } else {
                    craters[slot].setText("🐱");
                    craters[slot].setFont(craters[slot].getFont().deriveFont(35.0f));
                }
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

    }

    public void setAttentionTestController(AttentionTestController attentionTestController) {
        this.attentionTestController = attentionTestController;
    }

    private void handleCraterClick(int slot) {
        if (attentionTestController != null) {
            attentionTestController.userClick(slot);
        }
    }
}
