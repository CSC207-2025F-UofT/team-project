package view;

import interface_adapter.finish_round.FinishRoundState;
import interface_adapter.finish_round.FinishRoundViewModel;
import interface_adapter.finish_round.FinishRoundViewModelListener;
import interface_adapter.game_flow.GameMediator;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/**
 * View for the finish round use case
 */
public class FinishRoundView extends JPanel
        implements FinishRoundViewModelListener {
    private GameMediator mediator;

    private final FinishRoundViewModel viewModel;

    private final JLabel saveWarningLabel = new JLabel(" ");
    private final JLabel resultsLabel = new JLabel();
    private final JLabel pointsEarnedLabel = new JLabel();
    private final JLabel totalPointsLabel = new JLabel();
    private final JLabel answerLabel = new JLabel();
    private final JLabel landmarkLabel = new JLabel(" ");

    private final JButton viewStatsButton = new JButton("View Stats");
    private final JButton playAgainButton = new JButton("Play Again");
    private final JButton mainMenuButton = new JButton("Main Menu");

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

        answerLabel.setFont(answerLabel.getFont().deriveFont(Font.BOLD, 20f));
        answerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        landmarkLabel.setFont(landmarkLabel.getFont().deriveFont(Font.ITALIC, 14f));
        landmarkLabel.setForeground(Color.GRAY);
        landmarkLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        pointsEarnedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        totalPointsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        viewStatsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playAgainButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainMenuButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(saveWarningLabel);
        content.add(Box.createVerticalStrut(16));
        content.add(resultsLabel);
        content.add(Box.createVerticalStrut(16));
        content.add(answerLabel);
        content.add(Box.createVerticalStrut(4));
        content.add(landmarkLabel);
        content.add(Box.createVerticalStrut(16));
        content.add(pointsEarnedLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(totalPointsLabel);
        content.add(Box.createVerticalStrut(20));
        content.add(viewStatsButton);
        content.add(Box.createVerticalStrut(8));
        content.add(playAgainButton);
        content.add(Box.createVerticalStrut(8));
        content.add(mainMenuButton);

        add(content);

        viewStatsButton.addActionListener(event -> mediator.statsRequested());
        playAgainButton.addActionListener(event -> mediator.playRequested());
        mainMenuButton.addActionListener(event -> mediator.menuRequested());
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

        String landmark = state.getLandmark();
        landmarkLabel.setText(landmark == null || landmark.isBlank() ? " " : landmark);

        pointsEarnedLabel.setText("Points Earned: " + state.getPointsChange());
        totalPointsLabel.setText("Total Points: " + state.getTotalPoints());
    }

    public void setMediator(GameMediator mediator){
        this.mediator = mediator;
    }
}
