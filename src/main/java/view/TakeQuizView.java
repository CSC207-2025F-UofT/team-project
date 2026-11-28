package view;

import interface_adapter.take_quiz.TakeQuizController;
import interface_adapter.take_quiz.TakeQuizViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The Take quiz screen. Shows one question at a time with a progress bar,
 * then the matched library and every library's score.
 */

public class TakeQuizView extends JPanel implements PropertyChangeListener {
    private static final String QUESTION_CARD = "question";
    private static final String RESULT_CARD = "result";
    private static final int NO_OPTION = -1;
    private static final int PADDING = 16;
    private static final int TEXT_COLUMNS = 34;
    private static final int NAME_WIDTH = 230;
    private static final float HEADLINE_SIZE = 16f;

    private final TakeQuizViewModel viewModel;
    private final TakeQuizController controller;
    private final CardLayout cards = new CardLayout();

    // Question screen
    private final JProgressBar progressBar = new JProgressBar();
    private final JTextArea questionArea = new JTextArea(2, TEXT_COLUMNS);
    private final JPanel optionsPanel = new JPanel();
    private final List<JRadioButton> optionButtons = new ArrayList<>();
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton backButton = new JButton("Back");
    private final JButton nextButton = new JButton("Next");

    // Result screen
    private final JLabel headlineLabel = new JLabel(" ");
    private final JPanel scoresPanel = new JPanel();
    private final JButton continueButton = new JButton("Save or view history");
    private final JButton retakeButton = new JButton("Retake quiz");

    // When the user presses Back, re-select the answer they had picked
    private int optionToReselect = NO_OPTION;

    public TakeQuizView(TakeQuizViewModel viewModel, TakeQuizController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        setLayout(cards);
        add(buildQuestionPanel(), QUESTION_CARD);
        add(buildResultPanel(), RESULT_CARD);

        // Next -> send the answers so far plus this one
        nextButton.addActionListener(e -> {
            List<Integer> answers = new ArrayList<>(viewModel.getChosenIndices());
            answers.add(selectedOption());
            controller.execute(answers);
        });

        // Back -> send one fewer answer
        backButton.addActionListener(e -> {
            List<Integer> answers = viewModel.getChosenIndices();
            if (!answers.isEmpty()) {
                int last = answers.size() - 1;
                optionToReselect = answers.get(last);
                controller.execute(answers.subList(0, last));
            }
        });

        // Retake -> start again with no answers
        retakeButton.addActionListener(e -> controller.execute(List.of()));
    }

    public void addContinueListener(ActionListener listener) {
        continueButton.addActionListener(listener);
    }

    // presenter -> firePropertyChanged() -> callback -> this
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (viewModel.getError() != null) {
            errorLabel.setText(viewModel.getError());   // Stay on the same question
            return;
        }
        errorLabel.setText(" ");
        if (viewModel.isShowingResult()) {
            showResult();
        } else {
            showQuestion();
        }
    }

    private JPanel buildQuestionPanel() {
        progressBar.setStringPainted(true);

        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setEditable(false);
        questionArea.setFocusable(false);
        questionArea.setOpaque(false);
        questionArea.setFont(questionArea.getFont().deriveFont(Font.BOLD));

        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        errorLabel.setForeground(Color.RED);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(backButton);
        buttonPanel.add(nextButton);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        for (JComponent c : new JComponent[] {progressBar, questionArea, optionsPanel, errorLabel, buttonPanel}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(c);
            panel.add(Box.createVerticalStrut(PADDING / 2));
        }
        return panel;
    }

    private JPanel buildResultPanel() {
        headlineLabel.setFont(headlineLabel.getFont().deriveFont(Font.BOLD, HEADLINE_SIZE));
        scoresPanel.setLayout(new BoxLayout(scoresPanel, BoxLayout.Y_AXIS));
        scoresPanel.setBorder(BorderFactory.createTitledBorder("Your scores"));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(retakeButton);
        buttonPanel.add(continueButton);

        JPanel panel = new JPanel(new BorderLayout(0, PADDING));
        panel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        panel.add(headlineLabel, BorderLayout.NORTH);
        panel.add(scoresPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void showQuestion() {
        progressBar.setMaximum(viewModel.getTotalQuestions());
        progressBar.setValue(viewModel.getAnsweredCount());
        progressBar.setString(viewModel.getProgressText());
        questionArea.setText(viewModel.getQuestionText());

        // Rebuild the radio buttons for this question
        optionsPanel.removeAll();
        optionButtons.clear();
        ButtonGroup group = new ButtonGroup();
        for (String text : viewModel.getOptionTexts()) {
            JRadioButton button = new JRadioButton(text);
            group.add(button);
            optionButtons.add(button);
            optionsPanel.add(button);
        }
        if (optionToReselect >= 0 && optionToReselect < optionButtons.size()) {
            optionButtons.get(optionToReselect).setSelected(true);
        }
        optionToReselect = NO_OPTION;

        backButton.setEnabled(!viewModel.getChosenIndices().isEmpty());
        nextButton.setText(viewModel.isLastQuestion() ? "See my result" : "Next");

        cards.show(this, QUESTION_CARD);
        revalidate();
        repaint();
    }

    private void showResult() {
        headlineLabel.setText(viewModel.getResultHeadline());

        // One bar per library, highest first
        scoresPanel.removeAll();
        int top = Math.max(1, viewModel.getScores().values().stream().max(Integer::compare).orElse(1));
        for (Map.Entry<String, Integer> entry : viewModel.getScores().entrySet()) {
            JLabel name = new JLabel(entry.getKey());
            name.setPreferredSize(new Dimension(NAME_WIDTH, name.getPreferredSize().height));
            JProgressBar bar = new JProgressBar(0, top);
            bar.setValue(entry.getValue());
            bar.setStringPainted(true);
            bar.setString(String.valueOf(entry.getValue()));

            JPanel row = new JPanel(new BorderLayout(PADDING / 2, 0));
            row.add(name, BorderLayout.WEST);
            row.add(bar, BorderLayout.CENTER);
            scoresPanel.add(row);
        }

        cards.show(this, RESULT_CARD);
        revalidate();
        repaint();
    }

    /** Index of the selected option, or -1 if none (the interactor reports that as an error). */
    private int selectedOption() {
        for (int i = 0; i < optionButtons.size(); i++) {
            if (optionButtons.get(i).isSelected()) {
                return i;
            }
        }
        return NO_OPTION;
    }
}