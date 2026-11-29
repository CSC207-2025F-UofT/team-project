package view;

import entity.Question;
import interface_adapter.create_quiz.CreateQuizController;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CreateQuizView extends JPanel {
    private final JTextField nameField;
    private final JButton fetchButton;
    private final JButton saveButton;
    private final JButton goToPlayButton; // NEW BUTTON
    private final DefaultListModel<Question> listModel;
    private final JList<Question> questionList;
    private final JTextArea statusArea;
    private final JScrollPane statusScroll;

    private CreateQuizController controller;
    private List<Question> currentQuestions;

    public CreateQuizView() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        namePanel.add(new JLabel("Quiz Name:"));
        nameField = new JTextField(15);
        namePanel.add(nameField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fetchButton = new JButton("Fetch API Questions");
        saveButton = new JButton("Save Quiz to Database");
        saveButton.setEnabled(false);

        // NEW: Create the navigation button
        goToPlayButton = new JButton("Go to Play Quiz ▶");

        buttonPanel.add(fetchButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(goToPlayButton); // Add it to the panel

        topPanel.add(namePanel);
        topPanel.add(buttonPanel);

        listModel = new DefaultListModel<>();
        questionList = new JList<>(listModel);

        statusArea = new JTextArea(2, 20);
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setText(" Ready.");
        statusScroll = new JScrollPane(statusArea);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(questionList), BorderLayout.CENTER);
        add(statusScroll, BorderLayout.SOUTH);

        fetchButton.addActionListener(e -> {
            if (controller != null) {
                nameField.setText("");
                saveButton.setEnabled(false);
                controller.fetchQuestions("General", 5);
            }
        });

        saveButton.addActionListener(e -> {
            if (controller != null) {
                String quizName = nameField.getText().trim();
                if (quizName.isEmpty()) {
                    showError("Please enter a quiz name first.");
                    return;
                }
                controller.saveQuiz(quizName, currentQuestions);
                showSaveSuccess();
            }
        });

        // NEW: What happens when you click "Go to Play Quiz"
        goToPlayButton.addActionListener(e -> {
            // We will wire this up in AppBuilder!
            if (navigateToPlay != null) {
                navigateToPlay.run();
            }
        });
    }

    public void setController(CreateQuizController controller) {
        this.controller = controller;
    }

    public void showPreview(List<Question> questions) {
        this.currentQuestions = questions;
        listModel.clear();
        for (Question q : questions) listModel.addElement(q);
        saveButton.setEnabled(true);
        statusArea.setText("Success! Fetched " + questions.size() + " questions. Enter a name and click Save.");
    }

    public void showSaveSuccess() {
        statusArea.setText("Success! Quiz saved to database. Click 'Go to Play Quiz' to play it!");
        nameField.setText("");
        listModel.clear();
        saveButton.setEnabled(false);
    }

    public void showError(String error) {
        statusArea.setText("Error: " + error);
    }

    public String getViewName() {
        return "create quiz";
    }

    // NEW: A way for AppBuilder to inject the navigation logic
    private Runnable navigateToPlay;
    public void setNavigateToPlay(Runnable navigateToPlay) {
        this.navigateToPlay = navigateToPlay;
    }
}