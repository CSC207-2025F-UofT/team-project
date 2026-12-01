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
 * Last view for the Attention Test Use Case.
 */

public class AttentionTestResultsView extends JPanel implements ActionListener, AttentionTestViewModelListener {

    private final AttentionTestViewModel attentionTestViewModel;
    private AttentionTestController attentionTestController;

    private final JButton home;
    private final JLabel scoreLabel;
    private final JLabel missedTargetLabel;
    private final JLabel wrongTargetLabel;

    public AttentionTestResultsView(AttentionTestViewModel attentionTestViewModel) {

        this.attentionTestViewModel = attentionTestViewModel;
        this.attentionTestViewModel.addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        final JPanel buttons = new JPanel();

        JLabel title = new JLabel("Attention Test Results");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setPreferredSize(new Dimension(getWidth(), 45));

        scoreLabel = new JLabel("Score: ");
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        wrongTargetLabel = new JLabel("Wrong: ", SwingConstants.CENTER);
        wrongTargetLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        missedTargetLabel = new JLabel("Missed: ", SwingConstants.CENTER);
        missedTargetLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        home = new JButton("Return");
        home.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttons.add(home);

        home.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(home)) {
                            final AttentionTestState currentState = attentionTestViewModel.getState();
                            attentionTestController.executeReturnHome(currentState.getUsername());
                        }
                    }
                }
        );
        add(title);
        add(Box.createVerticalStrut(8));
        add(scoreLabel);
        add(missedTargetLabel);
        add(wrongTargetLabel);
        add(Box.createVerticalStrut(8));
        add(buttons);
    }

    @Override
    public void actionPerformed(ActionEvent evt) {
        System.out.println("Click " + evt.getActionCommand());
    }

    @Override
    public void stateChanged() {
        AttentionTestState state = attentionTestViewModel.getState();

        scoreLabel.setText(
                "Score: " + state.getScore() + " / 30"
        );

        wrongTargetLabel.setText("Wrong: " + state.getFalseTargets());

        missedTargetLabel.setText("Missed: " + state.getMissedTargets());

    }

    public void setAttentionTestController(AttentionTestController attentionTestController) {
        this.attentionTestController = attentionTestController;
    }
}
