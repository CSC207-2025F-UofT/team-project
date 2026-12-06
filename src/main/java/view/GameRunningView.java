package view;

import interface_adapter.game_running.GameRunningState;
import interface_adapter.game_running.GameRunningViewModel;
import interface_adapter.game_running.GameRunningViewModelListener;
import interface_adapter.game_running.LoadQuestionController;
import interface_adapter.game_running.QuestionInputController;
import interface_adapter.game_running.LogInputController;
import interface_adapter.main_menu.MainMenuSwitchController;
import interface_adapter.track_score.TrackScoreController;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class GameRunningView extends JPanel implements GameRunningViewModelListener {

    private final GameRunningViewModel gameRunningViewModel;
    private LoadQuestionController loadQuestionController = null;
    private QuestionInputController questionInputController = null;
    private LogInputController logInputController = null;
    private MainMenuSwitchController mainMenuSwitchController = null;
    private TrackScoreController trackScoreController = null;


    private final JLabel questionLabel = new JLabel("[Question Box]");
    private final JLabel[] answerLabels = new JLabel[8];
    private final JTextField answerInput = new JTextField(20);
    private final JLabel team1ScoreLabel = new JLabel("Team 1: 0");
    private final JLabel team2ScoreLabel = new JLabel("Team 2: 0");

    public GameRunningView(GameRunningViewModel gameRunningViewModel) {
        this.gameRunningViewModel = gameRunningViewModel;
        gameRunningViewModel.addListener(this);

        this.setUpDisplay();
    }

    private void setUpDisplay() {
        this.setSize(1000, 600);
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        ImageIcon familyFeudLogo = new ImageIcon("src/assets/logo.png");
        final JLabel title = new JLabel(familyFeudLogo);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel questionPanel = new JPanel();
        questionLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 24));
        questionLabel.setForeground(Color.decode("#F9EFE7"));
        questionPanel.add(questionLabel);
        questionPanel.setMaximumSize(new Dimension(1000, 50));
        questionPanel.setBackground(Color.decode("#111B7C"));


        final JPanel answers = new JPanel();
        answers.setLayout(new BoxLayout(answers, BoxLayout.X_AXIS));
        answers.setBackground(Color.decode("#111B7C"));

        final JPanel answersLeft = new JPanel();
        answersLeft.setLayout(new BoxLayout(answersLeft, BoxLayout.Y_AXIS));
        answersLeft.setBackground(Color.decode("#111B7C"));

        final JPanel answersRight = new JPanel();
        answersRight.setLayout(new BoxLayout(answersRight, BoxLayout.Y_AXIS));
        answersRight.setBackground(Color.decode("#111B7C"));


        for (int i = 0; i < answerLabels.length; i++){
            answerLabels[i] = new JLabel("_");
            answerLabels[i].setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 28));
            answerLabels[i].setForeground(Color.decode("#F9EFE7"));
            answerLabels[i].setPreferredSize(new Dimension(100, 50));
            answerLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
            if (i < answerLabels.length / 2) answersLeft.add(answerLabels[i]);
            else                             answersRight.add(answerLabels[i]);
        }

        answers.add(answersLeft);
        answers.add(Box.createRigidArea(new Dimension(200, 0))); // gap separating answers
        answers.add(answersRight);

        //SUBMIT SON
        final JPanel inputPanel = new JPanel();
        JButton submitAnswerButton = new JButton("Submit");
        submitAnswerButton.setBackground(Color.decode("#3048B6"));
        submitAnswerButton.setForeground(Color.decode("#F9EFE7"));
        submitAnswerButton.setOpaque(true);
        submitAnswerButton.setBorderPainted(false);
        answerInput.setForeground(Color.decode("#F9EFE7"));
        answerInput.setBackground(Color.decode("#3048B6"));
        inputPanel.add(answerInput);
        inputPanel.setBackground(Color.decode("#111B7C"));

        submitAnswerButton.addActionListener(
                evt -> {
                    this.questionInputController.execute(this.answerInput.getText());
                    this.answerInput.setText("");
                    GameRunningState state = gameRunningViewModel.getState();

                    if (state.getQuestionInputError() == null) {
                        String teamName = state.getActiveTeam();
                        String question = state.getQuestionText();
                        String guess = state.getGuess();
                        boolean correct = state.isCorrect();
                        int pointsAwarded = state.getPointsAwarded();
                        this.logInputController.execute(teamName, question, guess, correct, pointsAwarded);
                    }
                    // otherwise they stay around, next statechange they pop up again
                    // the load question error is done below, doesnt need to be done here, cause it doesnt possibly change
                    // and can just be reset as ssoon as its shown. Realistically doesnt need to be reset at all i dont think
                    // but it might be a bug idk bruh.
                    state.setQuestionInputError(null);
                    state.setWrongGuessMessage(null);
                    this.trackScoreController.execute(state.getTeam1Name(), state.getTeam2Name(), false);
                }
        );
        inputPanel.add(submitAnswerButton);

        final JPanel loadQuestionButtonPanel = new JPanel();
        JButton loadQuestionButton = new JButton("Load Question");
        loadQuestionButton.setBackground(Color.decode("#3048B6"));
        loadQuestionButton.setForeground(Color.decode("#F9EFE7"));
        loadQuestionButton.setOpaque(true);
        loadQuestionButton.setBorderPainted(false);
        loadQuestionButton.addActionListener(
                evt -> {
                    this.loadQuestionController.execute();
                }
        );
        loadQuestionButtonPanel.add(loadQuestionButton);
        loadQuestionButtonPanel.setBackground(Color.decode("#111B7C"));


        final JPanel summaryTriggerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton summaryTriggerButton = new JButton("Summary");
        summaryTriggerButton.setBackground(Color.decode("#3048B6"));
        summaryTriggerButton.setForeground(Color.decode("#F9EFE7"));
        summaryTriggerButton.setOpaque(true);
        summaryTriggerButton.setBorderPainted(false);
        summaryTriggerButton.addActionListener(
                evt -> {
                    this.mainMenuSwitchController.execute("game summary");
                }
        );
        summaryTriggerPanel.add(summaryTriggerButton);
        summaryTriggerPanel.setBackground(Color.decode("#111B7C"));
        // Ok so this line i got claude cause there were some crazy clippings going on and i truely didnt know what to do.
        summaryTriggerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, summaryTriggerPanel.getPreferredSize().height));

        final JPanel scorePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 100, 5));
        team1ScoreLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 24));
        team1ScoreLabel.setForeground(Color.decode("#F9EFE7"));
        team2ScoreLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 24));
        team2ScoreLabel.setForeground(Color.decode("#F9EFE7"));
        scorePanel.add(team1ScoreLabel);
        scorePanel.add(team2ScoreLabel);
        scorePanel.setBackground(Color.decode("#111B7C"));
        scorePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        this.add(title);
        this.add(scorePanel);
        // adding boxes between, makes it so they dont get squished when new question added.
        this.add(Box.createRigidArea(new Dimension(0, 20)));
        this.add(questionPanel);
        this.add(Box.createRigidArea(new Dimension(0, 20)));
        this.add(answers);
        this.add(inputPanel);
        this.add(loadQuestionButtonPanel);
        // the glue kind of soaks up the space above it.
        this.add(Box.createVerticalGlue());
        this.add(summaryTriggerPanel);
        //  this is a small bit under the summary button to stop it clipping. Holy cook.
        this.add(Box.createRigidArea(new Dimension(0, 10)));
        this.setBackground(Color.decode("#111B7C"));
    }

    @Override
    public void stateChanged() {
        GameRunningState state = gameRunningViewModel.getState();
        this.questionLabel.setText(state.getQuestionText());
        ArrayList<String> correctPlayerAnswers = state.getCorrectPlayerAnswers();
        for (int i = 0; i < state.getAnswerCount(); i++) {
            if (correctPlayerAnswers.get(i) != null) {
                String answerString = correctPlayerAnswers.get(i) + "  [" + state.getAnswerPoints(i) + "]";
                answerLabels[i].setText(answerString);
            }
            else {
                answerLabels[i].setText("[ " + (i + 1) + " ]");
            }
        }

        if (gameRunningViewModel.getState().getLoadQuestionError() != null) {
            JOptionPane.showMessageDialog(this, gameRunningViewModel.getState().getLoadQuestionError());
            state.setLoadQuestionError(null);
        }
        if (gameRunningViewModel.getState().getQuestionInputError() != null) {
            JOptionPane.showMessageDialog(this, gameRunningViewModel.getState().getQuestionInputError());
        }
        if  (gameRunningViewModel.getState().getWrongGuessMessage() != null) {
            JOptionPane.showMessageDialog(this, gameRunningViewModel.getState().getWrongGuessMessage());
        }
        if (!state.getTeam1Name().isEmpty()) {
            this.team1ScoreLabel.setText(state.getTeam1Name() + ": " + state.getTeam1Score());
            this.team2ScoreLabel.setText(state.getTeam2Name() + ": " + state.getTeam2Score());
        }
        if (state.getScoreError() != null) {
            JOptionPane.showMessageDialog(this, state.getScoreError());
            state.setScoreError(null);
        }
    }

    public void setLoadQuestionController(LoadQuestionController loadQuestionController) {
        this.loadQuestionController = loadQuestionController;
    }

    public void setQuestionInputController(QuestionInputController questionInputController) {
        this.questionInputController = questionInputController;
    }

    public void setLogInputController(LogInputController logInputController) {
        this.logInputController = logInputController;
    }

    public void setMainMenuSwitchController(MainMenuSwitchController mainMenuSwitchController) {
        this.mainMenuSwitchController = mainMenuSwitchController;
    }

    public void setTrackScoreController(TrackScoreController trackScoreController) {
        this.trackScoreController = trackScoreController;
    }
}
