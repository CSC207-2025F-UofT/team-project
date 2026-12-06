package view;

import interface_adapter.game_summary.GameSummaryState;
import interface_adapter.game_summary.GameSummaryViewModel;
import interface_adapter.game_summary.GameSummaryViewModelListener;
import interface_adapter.main_menu.MainMenuSwitchController;

import javax.swing.*;
import java.awt.*;

/**
 * The View shown at the end of the game: the result, the number of questions played,
 * and every guess grouped by round.
 */
public class GameSummaryView extends JPanel implements GameSummaryViewModelListener {

    // Positions of each value in a row: {round, question, team, guess, correct, points}
    // No magic numbers
    private static final int ROUND = 0;
    private static final int QUESTION = 1;
    private static final int TEAM = 2;
    private static final int GUESS = 3;
    private static final int CORRECT = 4;
    private static final int POINTS = 5;

    private final GameSummaryViewModel gameSummaryViewModel;
    private MainMenuSwitchController mainMenuSwitchController = null;

    private final JLabel resultLabel = new JLabel("[Winner]");
    private final JLabel questionCountLabel = new JLabel("[Questions Played]");
    private final JPanel roundsPanel = new JPanel();

    /**
     * Creates the Game Summary View and registers it as a listener on the view model.
     * @param gameSummaryViewModel the view model this view displays
     */
    public GameSummaryView(GameSummaryViewModel gameSummaryViewModel) {
        this.gameSummaryViewModel = gameSummaryViewModel;
        gameSummaryViewModel.addListener(this);

        this.setUpDisplay();
    }

    /**
     * Builds the layout: logo, result panel, and the scrollable list of rounds.
     */
    private void setUpDisplay() {
        this.setSize(1000, 600);
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        ImageIcon familyFeudLogo = new ImageIcon("src/assets/logo.png");
        final JLabel title = new JLabel(familyFeudLogo);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 24));
        resultLabel.setForeground(Color.decode("#F9EFE7"));
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        questionCountLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 18));
        questionCountLabel.setForeground(Color.decode("#F9EFE7"));
        questionCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultPanel.add(resultLabel);
        resultPanel.add(questionCountLabel);
        resultPanel.setMaximumSize(new Dimension(1000, 70));
        resultPanel.setBackground(Color.decode("#111B7C"));

        roundsPanel.setLayout(new BoxLayout(roundsPanel, BoxLayout.Y_AXIS));
        roundsPanel.setBackground(Color.decode("#111B7C"));

        final JScrollPane roundsScrollPane = new JScrollPane(roundsPanel);
        roundsScrollPane.setMaximumSize(new Dimension(900, 380));
        roundsScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        roundsScrollPane.setBackground(Color.decode("#111B7C"));

        final JPanel mainMenuTriggerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton summaryTriggerButton = new JButton("Main Menu");
        summaryTriggerButton.setBackground(Color.decode("#3048B6"));
        summaryTriggerButton.setForeground(Color.decode("#F9EFE7"));
        summaryTriggerButton.setOpaque(true);
        summaryTriggerButton.setBorderPainted(false);
        summaryTriggerButton.addActionListener(
                evt -> {
                    this.mainMenuSwitchController.execute("main menu");
                }
        );
        mainMenuTriggerPanel.add(summaryTriggerButton);
        mainMenuTriggerPanel.setBackground(Color.decode("#111B7C"));

        this.add(title);
        this.add(Box.createRigidArea(new Dimension(0, 10)));
        this.add(resultPanel);
        this.add(Box.createRigidArea(new Dimension(0, 10)));
        this.add(roundsScrollPane);
        this.add(Box.createVerticalGlue());
        this.add(mainMenuTriggerPanel);
        this.setBackground(Color.decode("#111B7C"));

    }

    /**
     * Redraws the whole summary from the current state. Rows arrive in the order they were played,
     * so a new round heading is added whenever the round number changes.
     */
    @Override
    public void stateChanged() {
        GameSummaryState state = gameSummaryViewModel.getState();

        if (state.getTeamWon().isEmpty()) {
            resultLabel.setText("It's a tie!");
        }
        else {
            resultLabel.setText(state.getTeamWon() + " beat " + state.getTeamLost());
        }
        questionCountLabel.setText("Questions played: " + state.getQuestionCount());


        roundsPanel.removeAll();

        String currentRound = "";
        for (String[] row : state.getRows()) {
            if (!row[ROUND].equals(currentRound)) {
                currentRound = row[ROUND];

                final JLabel roundLabel = new JLabel("Round " + row[ROUND] + ": " + row[QUESTION]);
                roundLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 20));
                roundLabel.setForeground(Color.decode("#F9EFE7"));
                roundsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                roundsPanel.add(roundLabel);
            }

            final JLabel guessLabel = new JLabel(
                    row[TEAM] + " guessed \"" + row[GUESS] + "\": " + row[CORRECT] + " (" + row[POINTS] + " pts)");
            guessLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 16));
            guessLabel.setForeground(Color.decode("#F9EFE7"));
            roundsPanel.add(guessLabel);
        }

        //cause we update with each log we need ts
        roundsPanel.revalidate();
        roundsPanel.repaint();
    }

    public void setMainMenuSwitchController(MainMenuSwitchController mainMenuSwitchController) {
        this.mainMenuSwitchController = mainMenuSwitchController;
    }
}
