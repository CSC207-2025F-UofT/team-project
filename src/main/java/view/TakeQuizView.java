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
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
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
 * clicking an answer moves on to the next question.
 * "See my result" then shows the matched library.
 */

public class TakeQuizView extends JPanel implements PropertyChangeListener {
    private static final String QUESTION_CARD = "question";
    private static final String RESULT_CARD = "result";
    private static final int NO_OPTION = -1;
    private static final int PADDING = 16;
    private static final int TEXT_COLUMNS = 34;
    private static final int OPTION_GAP = 6;
    private static final float LIBRARY_NAME_SIZE = 26f;
    private static final int DESCRIPTION_WIDTH = 340;
    private static final Color NOTICE_BACKGROUND = new Color(0xFFF4E0);
    private static final Color NOTICE_BORDER = new Color(0xE0A43A);
    private static final Color NOTICE_TEXT = new Color(0x6B4A0F);

    private static final Map<String, Color[]> LIBRARY_COLOURS = Map.of(
            "ROBARTS", new Color[] {new Color(0x5B6770), new Color(0xEEF1F3)},
            "GERSTEIN", new Color[] {new Color(0x1F7A6B), new Color(0xE8F4F1)},
            "GRAHAM", new Color[] {new Color(0x7A2E3A), new Color(0xF6EAEC)},
            "EMMANUEL", new Color[] {new Color(0x2D4A8A), new Color(0xEAEFF8)},
            "UC", new Color[] {new Color(0x9A7B2F), new Color(0xF7F2E6)},
            "THOMAS_FISHER", new Color[] {new Color(0x6B4426), new Color(0xF4ECE4)});


    private final TakeQuizViewModel viewModel;
    private final TakeQuizController controller;
    private final CardLayout cards = new CardLayout();

    // Question screen
    private final JProgressBar progressBar = new JProgressBar();
    private final JTextArea questionArea = new JTextArea(2, TEXT_COLUMNS);
    private final JPanel optionsPanel = new JPanel();
    private final JLabel lastQuestionLabel =
            new JLabel("Last question! Choose an answer to see your result.");
    private final JButton backButton = new JButton("Back");
    private final JButton seeResultButton = new JButton("See my result");

    // Result screen
    private final JPanel resultPanel = new JPanel();
    private final JLabel libraryLabel = new JLabel(" ");
    private final JLabel descriptionLabel = new JLabel(" ");
    private final JButton continueButton = new JButton("Save my result");
    private final JButton retakeButton = new JButton("Retake quiz");
    private final JButton mapButton =
            new JButton("View library on map");

    // When the user presses Back, re-select the answer they had picked
    private int optionToReselect = NO_OPTION;

    // On the last question, sent when see my result is pressed.
    private int pickedOnLastQuestion = NO_OPTION;

    public TakeQuizView(TakeQuizViewModel viewModel, TakeQuizController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        setLayout(cards);
        add(buildQuestionPanel(), QUESTION_CARD);
        add(buildResultPanel(), RESULT_CARD);

        // Back -> send one fewer answer
        backButton.addActionListener(e -> {
            List<Integer> answers = viewModel.getChosenIndices();
            if (!answers.isEmpty()) {
                int last = answers.size() - 1;
                optionToReselect = answers.get(last);
                controller.execute(answers.subList(0, last));
            }
        });

        // See my result
        seeResultButton.addActionListener(e -> {
            if (pickedOnLastQuestion != NO_OPTION) {
                answer(pickedOnLastQuestion);
            }
        });

        // Retake -> start again with no answers
        retakeButton.addActionListener(e -> controller.execute(List.of()));
    }

    public void addContinueListener(ActionListener listener) {
        continueButton.addActionListener(listener);
    }
    public void addMapListener(ActionListener listener) {
        mapButton.addActionListener(listener);
    }

    public void addRetakeListener(ActionListener listener) {
        retakeButton.addActionListener(listener);
    }

    /** Adds a component under the result buttons, e.g. the save result / view history strip. */
    public void addBelowResult(JComponent component) {
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultPanel.add(component, resultPanel.getComponentCount() - 1);   // before the bottom glue
    }

    // presenter -> firePropertyChanged() -> callback -> this
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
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

        lastQuestionLabel.setOpaque(true);
        lastQuestionLabel.setBackground(NOTICE_BACKGROUND);
        lastQuestionLabel.setForeground(NOTICE_TEXT);
        lastQuestionLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NOTICE_BORDER),
                BorderFactory.createEmptyBorder(OPTION_GAP, OPTION_GAP * 2, OPTION_GAP, OPTION_GAP * 2)));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(backButton);
        buttonPanel.add(seeResultButton);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        for (JComponent c : new JComponent[] {progressBar, questionArea, optionsPanel, lastQuestionLabel, buttonPanel}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(c);
            panel.add(Box.createVerticalStrut(PADDING / 2));
        }
        return panel;
    }

    private JPanel buildResultPanel() {
        JLabel introLabel = new JLabel("You'll meet the love of your life at");
        libraryLabel.setFont(libraryLabel.getFont().deriveFont(Font.BOLD, LIBRARY_NAME_SIZE));
        // HTML labels stretch to the full width, so centre the text inside them
        descriptionLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(retakeButton);
        buttonPanel.add(continueButton);
        buttonPanel.add(mapButton);

        // Everything centred, with space above and below
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        resultPanel.add(Box.createVerticalGlue());
        for (JComponent c : new JComponent[] {introLabel, libraryLabel, descriptionLabel, buttonPanel}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            resultPanel.add(c);
            resultPanel.add(Box.createVerticalStrut(PADDING));
        }
        resultPanel.add(Box.createVerticalGlue());
        return resultPanel;
    }

    private void showQuestion() {
        progressBar.setMaximum(viewModel.getTotalQuestions());
        progressBar.setValue(viewModel.getAnsweredCount());
        progressBar.setString(viewModel.getProgressText());
        questionArea.setText(viewModel.getQuestionText());

        boolean last = viewModel.isLastQuestion();
        lastQuestionLabel.setVisible(last);
        seeResultButton.setVisible(last);
        seeResultButton.setEnabled(false);
        pickedOnLastQuestion = NO_OPTION;

        // One button per option, clicking it answers and moves on
        optionsPanel.removeAll();
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < viewModel.getOptionTexts().size(); i++) {
            JToggleButton button = new JToggleButton(viewModel.getOptionTexts().get(i));
            button.setHorizontalAlignment(JToggleButton.LEFT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setSelected(i == optionToReselect);   // after Back, show the answer picked before

            group.add(button);

            int choice = i;
            if (last) {
                button.addActionListener(e -> {
                    pickedOnLastQuestion = choice;
                    seeResultButton.setEnabled(true);
                });
            } else {
                button.addActionListener(e -> answer(choice));
            }
            optionsPanel.add(button);
            optionsPanel.add(Box.createVerticalStrut(OPTION_GAP));
        }
        optionToReselect = NO_OPTION;

        backButton.setEnabled(!viewModel.getChosenIndices().isEmpty());

        cards.show(this, QUESTION_CARD);
        revalidate();
        repaint();
    }

    private void showResult() {
        libraryLabel.setText(viewModel.getMatchedLibraryName());
        // HTML lets the description wrap onto several centred lines
        descriptionLabel.setText("<html><div style='text-align:center; width:" + DESCRIPTION_WIDTH + "px'>"
                + viewModel.getMatchedLibraryDescription() + "</div></html>");

        Color[] colours = LIBRARY_COLOURS.get(viewModel.getMatchedLibraryId());
        if (colours != null) {
            libraryLabel.setForeground(colours[0]);
            resultPanel.setBackground(colours[1]);
        }
        cards.show(this, RESULT_CARD);
        revalidate();
        repaint();
    }

    private void answer(int choice) {
        List<Integer> answers = new ArrayList<>(viewModel.getChosenIndices());
        answers.add(choice);
        controller.execute(answers);
    }
}

