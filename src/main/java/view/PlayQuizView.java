package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

import interface_adapter.play_quiz.PlayQuizController;
import interface_adapter.play_quiz.PlayQuizState;
import interface_adapter.play_quiz.PlayQuizViewModel;
import interface_adapter.view_results.ViewResultsController;

/**
 * The screen where a player answers a quiz one question at a time.
 * It only displays the PlayQuizState and forwards clicks and key presses to the
 * controller.
 *
 * <p>
 * Keyboard: 1-9 pick an answer, Enter goes to the next question, Esc goes back.
 * </p>
 */
public class PlayQuizView extends JPanel implements PropertyChangeListener {
  private static final int NOTHING_SELECTED = -1;
  private static final int QUESTION_WIDTH = 330;
  private static final int CHOICE_WIDTH = 290;
  private static final String PICK_CARD = "pick";
  private static final String QUESTION_CARD = "question";
  private static final String RESULT_CARD = "result";

  private final String viewName = PlayQuizViewModel.VIEW_NAME;
  private PlayQuizController playQuizController;
  private PlayQuizState shownState;

  /**
   * Asks the player to confirm quitting a quiz in progress. Replaceable for
   * testing.
   */
  private BooleanSupplier confirmQuit = this::askToQuit;

  private final CardLayout cardLayout = new CardLayout();
  private final JPanel cards = new JPanel(cardLayout);
  private String visibleCard = PICK_CARD;

  private final JButton backButton = new JButton("← Back");
  private final JLabel nameLabel = new JLabel();
  private final JLabel errorLabel = new JLabel(" ");

  // Temporary way to pick a quiz until the Browse screen (use case 4) calls
  // PlayQuizController.startQuiz itself. Delete this card once that is wired up.
  private final JTextField quizIdField = new JTextField(14);
  private final JButton startButton = new JButton("Start");

  private final JLabel progressLabel = new JLabel();
  private final JProgressBar progressBar = new JProgressBar();
  private final JLabel questionLabel = new JLabel();
  private final JPanel choicesPanel = new JPanel();
  private final List<JRadioButton> choiceButtons = new ArrayList<>();
  private final JButton skipButton = new JButton("Skip");
  private final JButton nextButton = new JButton("Next");

  private final JLabel resultLabel = new JLabel();
  private final JButton playAgainButton = new JButton("Play again");
  private final JButton doneButton = new JButton("Done");

  private ViewResultsController viewResultsController;
  private final JButton resultsButton = new JButton("View results");

  public PlayQuizView(PlayQuizViewModel playQuizViewModel) {
    playQuizViewModel.addPropertyChangeListener(this);

    setLayout(new BorderLayout());
    setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    add(buildTopBar(), BorderLayout.NORTH);
    cards.add(buildPickCard(), PICK_CARD);
    cards.add(buildQuestionCard(), QUESTION_CARD);
    cards.add(buildResultCard(), RESULT_CARD);
    add(cards, BorderLayout.CENTER);
    errorLabel.setForeground(new Color(190, 30, 30));
    add(errorLabel, BorderLayout.SOUTH);

    backButton.setToolTipText("Esc");
    skipButton.setToolTipText("Skip this question");
    nextButton.setToolTipText("Enter (pick an answer with 1-9)");
    addListeners();
    addKeyShortcuts();
    showState(playQuizViewModel.getState());
  }

  public String getViewName() {
    return viewName;
  }

  public void setPlayQuizController(PlayQuizController playQuizController) {
    this.playQuizController = playQuizController;
  }

  public void setViewResultsController(ViewResultsController viewResultsController) {
    this.viewResultsController = viewResultsController;
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    showState((PlayQuizState) evt.getNewValue());
  }

  private JPanel buildTopBar() {
    final JPanel topBar = new JPanel(new BorderLayout(10, 0));
    topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
    nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 15f));
    topBar.add(backButton, BorderLayout.WEST);
    topBar.add(nameLabel, BorderLayout.CENTER);
    return topBar;
  }

  private JPanel buildPickCard() {
    final JPanel pick = new JPanel(new FlowLayout(FlowLayout.LEFT));
    pick.add(new JLabel("Quiz ID:"));
    pick.add(quizIdField);
    pick.add(startButton);
    return pick;
  }

  private JPanel buildQuestionCard() {
    final JPanel question = new JPanel(new BorderLayout(0, 8));

    final JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    progressBar.setAlignmentX(LEFT_ALIGNMENT);
    progressLabel.setAlignmentX(LEFT_ALIGNMENT);
    questionLabel.setAlignmentX(LEFT_ALIGNMENT);
    questionLabel.setFont(questionLabel.getFont().deriveFont(15f));
    questionLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
    header.add(progressLabel);
    header.add(progressBar);
    header.add(questionLabel);

    choicesPanel.setLayout(new BoxLayout(choicesPanel, BoxLayout.Y_AXIS));

    final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttons.add(skipButton);
    buttons.add(nextButton);

    question.add(header, BorderLayout.NORTH);
    question.add(choicesPanel, BorderLayout.CENTER);
    question.add(buttons, BorderLayout.SOUTH);
    return question;
  }

  private JPanel buildResultCard() {
    final JPanel result = new JPanel(new BorderLayout());
    resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 20f));
    resultLabel.setHorizontalAlignment(JLabel.CENTER);
    final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttons.add(resultsButton);
    buttons.add(playAgainButton);
    buttons.add(doneButton);
    result.add(resultLabel, BorderLayout.CENTER);
    result.add(buttons, BorderLayout.SOUTH);
    return result;
  }

  private void addListeners() {
    startButton.addActionListener(evt -> startQuiz());
    quizIdField.addActionListener(evt -> startQuiz());
    nextButton.addActionListener(evt -> playQuizController.answerQuestion(getSelectedChoiceIndex()));
    skipButton.addActionListener(evt -> playQuizController.answerQuestion(NOTHING_SELECTED));
    backButton.addActionListener(evt -> goBack());
    doneButton.addActionListener(evt -> playQuizController.quitQuiz());
    playAgainButton.addActionListener(evt -> playQuizController.startQuiz(shownState.getQuizId()));
    resultsButton.addActionListener(evt -> viewResultsController.execute(shownState.getAttemptId()));
  }

  private void addKeyShortcuts() {
    for (int i = 1; i <= 9; i++) {
      final int choiceIndex = i - 1;
      bindKey(KeyStroke.getKeyStroke(Character.forDigit(i, 10)), "choice" + i, () -> selectChoice(choiceIndex));
    }
    bindKey(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "next", () -> {
      if (QUESTION_CARD.equals(visibleCard) && nextButton.isEnabled()) {
        nextButton.doClick();
      }
    });
    bindKey(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", () -> {
      if (backButton.isVisible()) {
        backButton.doClick();
      }
    });
  }

  private void bindKey(KeyStroke key, String name, Runnable action) {
    getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(key, name);
    getActionMap().put(name, new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent evt) {
        if (isShowing()) {
          action.run();
        }
      }
    });
  }

  private void startQuiz() {
    playQuizController.startQuiz(quizIdField.getText().trim());
  }

  private void goBack() {
    if (QUESTION_CARD.equals(visibleCard) && !confirmQuit.getAsBoolean()) {
      return;
    }
    playQuizController.quitQuiz();
  }

  private boolean askToQuit() {
    final int answer = JOptionPane.showConfirmDialog(this,
        "Quit this quiz? Your answers so far won't be saved.",
        "Quit quiz", JOptionPane.YES_NO_OPTION);
    return answer == JOptionPane.YES_OPTION;
  }

  private void showState(PlayQuizState state) {
    shownState = state;
    final String card;
    if (state.isFinished()) {
      card = RESULT_CARD;
    } else if (!state.getQuestionText().isEmpty()) {
      card = QUESTION_CARD;
    } else {
      card = PICK_CARD;
    }

    nameLabel.setText(state.getQuizName());
    errorLabel.setText(state.getErrorMessage().isEmpty() ? " " : state.getErrorMessage());
    backButton.setVisible(!PICK_CARD.equals(card));

    // An error means the same question is still on screen, so keep the player's
    // selection.
    if (state.getErrorMessage().isEmpty()) {
      showQuestion(state);
      resultLabel.setText(state.getResultText());
    }

    visibleCard = card;
    cardLayout.show(cards, card);
    revalidate();
    repaint();
    focusFor(card);
  }

  private void showQuestion(PlayQuizState state) {
    progressLabel.setText(state.getProgressText());
    progressBar.setMaximum(Math.max(state.getTotalQuestions(), 1));
    progressBar.setValue(state.getQuestionNumber());
    questionLabel.setText(wrap("<b>" + escape(state.getQuestionText()) + "</b>", QUESTION_WIDTH));
    nextButton.setText(state.getActionButtonText());
    nextButton.setEnabled(false);
    showChoices(state.getChoices());
  }

  private void showChoices(List<String> choices) {
    choicesPanel.removeAll();
    choiceButtons.clear();
    final ButtonGroup group = new ButtonGroup();
    for (int i = 0; i < choices.size(); i++) {
      final JRadioButton button = new JRadioButton(wrap((i + 1) + ".  " + escape(choices.get(i)), CHOICE_WIDTH));
      button.addActionListener(evt -> nextButton.setEnabled(true));
      group.add(button);
      choiceButtons.add(button);
      choicesPanel.add(button);
    }
  }

  private void selectChoice(int choiceIndex) {
    if (QUESTION_CARD.equals(visibleCard) && choiceIndex < choiceButtons.size()) {
      choiceButtons.get(choiceIndex).doClick();
    }
  }

  private void focusFor(String card) {
    if (PICK_CARD.equals(card)) {
      quizIdField.requestFocusInWindow();
    } else if (QUESTION_CARD.equals(card) && !choiceButtons.isEmpty()) {
      choiceButtons.get(0).requestFocusInWindow();
    } else if (RESULT_CARD.equals(card)) {
      playAgainButton.requestFocusInWindow();
    }
  }

  private int getSelectedChoiceIndex() {
    for (int i = 0; i < choiceButtons.size(); i++) {
      if (choiceButtons.get(i).isSelected()) {
        return i;
      }
    }
    return NOTHING_SELECTED;
  }

  /**
   * Wraps text in HTML with a fixed width so long text breaks onto several lines
   * instead of being cut off at the edge of the window.
   */
  private static String wrap(String html, int width) {
    return "<html><body style='width: " + width + "px'>" + html + "</body></html>";
  }

  /**
   * Escapes angle brackets so question text can never break the HTML above.
   */
  private static String escape(String text) {
    return text.replace("<", "&lt;").replace(">", "&gt;");
  }
}