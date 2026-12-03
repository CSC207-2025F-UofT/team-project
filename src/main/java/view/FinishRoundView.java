package view;

import interface_adapter.check_stats.CheckStatsController;
import interface_adapter.finish_round.FinishRoundState;
import interface_adapter.finish_round.FinishRoundViewModel;
import interface_adapter.finish_round.FinishRoundViewModelListener;
import interface_adapter.start_round.StartRoundController;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/**
 * View for the finish round use case
 */
public class FinishRoundView extends JPanel
        implements FinishRoundViewModelListener {
    private CheckStatsController checkStatsController;
    private StartRoundController startRoundController;

    private final FinishRoundViewModel viewModel;

    private final JLabel saveWarningLabel = new JLabel(" ");
    private final JLabel resultsLabel = new JLabel();
    private final JLabel pointsEarnedLabel = new JLabel();
    private final JLabel totalPointsLabel = new JLabel();
    private final JLabel answerLabel = new JLabel();

    private final JButton viewStatsButton = new JButton("View Stats");
    private final JButton playAgainButton = new JButton("Play Again");

    public FinishRoundView(FinishRoundViewModel viewModel){
        this.viewModel = Objects.requireNonNull(viewModel);
        this.viewModel.addListener(this);
        setName(FinishRoundViewModel.VIEW_NAME);
        setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));

        saveWarningLabel.setForeground(Color.RED);
        saveWarningLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        resultsLabel.setFont(resultsLabel.getFont().deriveFont(Font.BOLD, 24f));
        resultsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultsLabel.setFont(resultsLabel.getFont().deriveFont(Font.BOLD, 24f));
        answerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        pointsEarnedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        totalPointsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        viewStatsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playAgainButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(saveWarningLabel);
        content.add(Box.createVerticalStrut(16));
        content.add(resultsLabel);
        content.add(Box.createVerticalStrut(16));
        content.add(answerLabel);
        content.add(Box.createVerticalStrut(16));
        content.add(pointsEarnedLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(totalPointsLabel);
        content.add(Box.createVerticalStrut(20));
        content.add(viewStatsButton);
        content.add(Box.createVerticalStrut(8));
        content.add(playAgainButton);

        add(content);

        viewStatsButton.addActionListener(event -> {
            String username = viewModel.getState().getUsername();
            checkStatsController.execute(username);
        });

        playAgainButton.addActionListener(event -> {
            startRoundController.execute();
        });
        render();
    }

    @Override
    public void stateChanged(){
        if (SwingUtilities.isEventDispatchThread()){
            render();
        } else {
            SwingUtilities.invokeLater(this :: render);
        }
    }

    private void render() {
        FinishRoundState state = viewModel.getState();

        String warning = state.getSaveWarning();
        saveWarningLabel.setText(
                warning == null || warning.isBlank() ? " " : warning);

        resultsLabel.setText(
                state.isWon() ? "Congratulations" : "Better Luck Next Time");

        answerLabel.setText("The answer was: " + state.getCorrectAnswer());

        pointsEarnedLabel.setText("Points Earned: " + state.getPointsChange());
        totalPointsLabel.setText("Total Points: " + state.getTotalPoints());
    }

    // note these need to be called during setup??
    public void setCheckStatsController(CheckStatsController controller){
        this.checkStatsController = controller;
    }

    public void setStartRoundController(StartRoundController controller){
        this.startRoundController = controller;
    }
}
