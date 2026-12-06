package view;

import interface_adapter.add_question.AddQuestionController;
import interface_adapter.add_question.AddQuestionState;
import interface_adapter.add_question.AddQuestionViewModel;
import interface_adapter.add_question.AddQuestionViewModelListener;
import interface_adapter.main_menu.MainMenuSwitchController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Swing view panel allowing users to create and save questions along with
 * their answers, point values, and accepted variants.
 */
public class AddQuestionView extends JPanel implements AddQuestionViewModelListener {

    private static final Color BG_BLUE = Color.decode("#111B7C");
    private static final Color FIELD_BLUE = Color.decode("#3048B6");
    private static final Color TEXT_WHITE = Color.decode("#F9EFE7");

    private final AddQuestionViewModel addQuestionViewModel;
    private AddQuestionController addQuestionController = null;
    private MainMenuSwitchController mainMenuSwitchController = null;

    private final JTextField questionInput = new JTextField(30);
    private static final int MAX_ANSWERS = 8;
    private static final int MAX_QUESTIONS = 8;

    private final JLabel countLabel = new JLabel("Questions Added: 0 / " + MAX_QUESTIONS);
    private final JTextField[] answerFields = new JTextField[MAX_ANSWERS];
    private final JTextField[] scoreFields = new JTextField[MAX_ANSWERS];
    private final JTextField[] variantFields = new JTextField[MAX_ANSWERS];
    private final JButton saveButton = new JButton("Save Question");
    private final JButton backButton = new JButton("Back");

    /**
     *Contructs an AddQuestionView with the given ViewModel and initializes the UI components.
     *
     * @param addQuestionViewModel the ViewModel managing state and notifications for this view
     */
    public AddQuestionView(AddQuestionViewModel addQuestionViewModel) {
        this.addQuestionViewModel = addQuestionViewModel;
        this.addQuestionViewModel.addListener(this);
        this.setUpDisplay();
    }

    /**
     * Initializes and arranges all components (logo, title, question input, answer
     * fields, and buttons).
     */
    private void setUpDisplay() {
        this.setSize(1000, 600);
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setBackground(BG_BLUE);

        final JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_BLUE);
        headerPanel.setMaximumSize(new Dimension(880, 75));

        ImageIcon logo = new ImageIcon("src/assets/logo.png");
        Image scaledLogo = logo.getImage().getScaledInstance(200, -1, Image.SCALE_SMOOTH);
        final JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));

        final JLabel title = new JLabel("Add Question", SwingConstants.CENTER);
        title.setFont(new Font("Bernard MT Condensed", Font.PLAIN, 40));
        title.setForeground(TEXT_WHITE);

        final JPanel rightSpacer = new JPanel();
        rightSpacer.setBackground(BG_BLUE);
        rightSpacer.setPreferredSize(new Dimension(120, 1));

        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(title, BorderLayout.CENTER);
        headerPanel.add(rightSpacer, BorderLayout.EAST);

        countLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 15));
        countLabel.setForeground(TEXT_WHITE);
        countLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel questionPanel = new JPanel();
        questionPanel.setBackground(BG_BLUE);
        final JLabel questionLabel = new JLabel("Question: ");
        questionLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 18));
        questionLabel.setForeground(TEXT_WHITE);
        questionPanel.add(questionLabel);
        questionPanel.add(questionInput);
        questionPanel.setMaximumSize(new Dimension(1000, 50));

        final JPanel answersPanel = new JPanel();
        answersPanel.setBackground(BG_BLUE);
        answersPanel.setLayout(new GridLayout(MAX_ANSWERS + 1, 3, 15, 10));
        answersPanel.setMaximumSize(new Dimension(850, 260));

        final JLabel primaryHeader = new JLabel("Primary Answer", SwingConstants.CENTER);
        primaryHeader.setForeground(Color.WHITE);

        final JLabel scoreHeader = new JLabel("Score (Points)", SwingConstants.CENTER);
        scoreHeader.setForeground(Color.WHITE);

        final JLabel variantsHeader = new JLabel("Variants (comma-separated)",
                SwingConstants.CENTER);
        variantsHeader.setForeground(Color.WHITE);

        answersPanel.add(primaryHeader);
        answersPanel.add(scoreHeader);
        answersPanel.add(variantsHeader);

        for (int i = 0; i < MAX_ANSWERS; i++) {
            answerFields[i] = new JTextField(15);
            scoreFields[i] = new JTextField(5);
            variantFields[i] = new JTextField(20);

            answersPanel.add(answerFields[i]);
            answersPanel.add(scoreFields[i]);
            answersPanel.add(variantFields[i]);
        }

        final JScrollPane scrollPane = new JScrollPane(answersPanel);
        scrollPane.setMaximumSize(new Dimension(880, 300));
        scrollPane.getViewport().setBackground(BG_BLUE);
        scrollPane.setBorder(BorderFactory.createLineBorder(FIELD_BLUE));

        final JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setBackground(BG_BLUE);
        buttonPanel.setMaximumSize(new Dimension(880, 45));

        backButton.setFont(new Font("Bernard MT Condensed", Font.PLAIN, 22));
        backButton.setBackground(FIELD_BLUE);
        backButton.setForeground(TEXT_WHITE);
        backButton.setOpaque(true);
        backButton.setBorderPainted(false);
        backButton.setPreferredSize(new Dimension(200, 42));
        backButton.addActionListener(evt -> {
            if (this.mainMenuSwitchController != null) {
                this.mainMenuSwitchController.execute("main menu");
            }
        });

        saveButton.setFont(new Font("Bernard MT Condensed", Font.PLAIN, 22));
        saveButton.setBackground(FIELD_BLUE);
        saveButton.setForeground(TEXT_WHITE);
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.setPreferredSize(new Dimension(200, 42));
        saveButton.addActionListener(evt -> handleSubmit());

        buttonPanel.add(backButton, BorderLayout.WEST);
        buttonPanel.add(saveButton, BorderLayout.EAST);

        this.add(Box.createRigidArea(new Dimension(0, 15)));
        this.add(headerPanel);
        this.add(Box.createRigidArea(new Dimension(0, 10)));
        this.add(countLabel);
        this.add(Box.createRigidArea(new Dimension(0, 15)));
        this.add(questionPanel);
        this.add(Box.createRigidArea(new Dimension(0, 10)));
        this.add(scrollPane);
        this.add(Box.createRigidArea(new Dimension(0, 15)));
        this.add(buttonPanel);
    }

    /**
     * Collects non-empty answers, validates scores, and forwards the input to the controller.
     */
    private void handleSubmit() {
        if (addQuestionController == null) {
            return;
        }

        String questionText = questionInput.getText();
        List<String> primaryAnswers = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();
        List<List<String>> acceptedVariants = new ArrayList<>();

        for (int i = 0; i < MAX_ANSWERS; i++) {
            String ansText = answerFields[i].getText().trim();
            String scoreText = scoreFields[i].getText().trim();
            String varText = variantFields[i].getText().trim();

            // Only process rows where the user entered an answer or score
            if (!ansText.isEmpty() || !scoreText.isEmpty()) {
                primaryAnswers.add(ansText);

                try {
                    scores.add(Integer.parseInt(scoreText));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this,
                            "Score on row " + (i + 1) + " must be a valid integer!",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (varText.isEmpty()) {
                    acceptedVariants.add(new ArrayList<>());
                } else {
                    List<String> vars = new ArrayList<>();
                    for (String v : varText.split(",")) {
                        if (!v.trim().isEmpty()) {
                            vars.add(v.trim());
                        }
                    }
                    acceptedVariants.add(vars);
                }
            }
        }
        addQuestionController.execute(questionText, primaryAnswers, scores, acceptedVariants);
    }

    /**
     * Responds to state updates from the ViewModel by displaying error or success
     * dialogs.
     * Updating the question counter, and returning to the main menu once the limit is reached
     */
    @Override
    public void stateChanged() {
        AddQuestionState state = addQuestionViewModel.getState();

        if (state.getErrorMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getErrorMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } else if (state.getSuccessMessage() != null) {
            int count = state.getQuestionsAdded();
            countLabel.setText("Questions Added: " + count + " / " + MAX_QUESTIONS);

            if (count >= MAX_QUESTIONS) {
                JOptionPane.showMessageDialog(this,
                        "All " + MAX_QUESTIONS + " questions have been added for this game!",
                        "Completed", JOptionPane.INFORMATION_MESSAGE);
                saveButton.setEnabled(false);
                if (this.mainMenuSwitchController != null) {
                    this.mainMenuSwitchController.execute("main menu");
                }
            } else {
                JOptionPane.showMessageDialog(this, state.getSuccessMessage(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            }
            clearFields();
        }
    }

    /**
     * Resets all fields to empty.
     */
    private void clearFields() {
        questionInput.setText("");
        for (int i = 0; i < MAX_ANSWERS; i++) {
            answerFields[i].setText("");
            scoreFields[i].setText("");
            variantFields[i].setText("");
        }
    }

    public void setAddQuestionController(AddQuestionController controller) {
        this.addQuestionController = controller;
    }

    public void setMainMenuSwitchController(MainMenuSwitchController controller) {
        this.mainMenuSwitchController = controller;
    }
}
