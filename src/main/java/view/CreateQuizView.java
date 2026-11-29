package view;

import entity.Question;
import interface_adapter.create_quiz.CreateQuizController;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CreateQuizView extends JPanel {
    private final JButton fetchButton;
    private final DefaultListModel<Question> listModel;
    private final JList<Question> questionList;

    // Changed from JLabel to JTextArea so you can copy text
    private final JTextArea statusArea;
    private final JScrollPane statusScroll;

    private CreateQuizController controller;

    public CreateQuizView() {
        setLayout(new BorderLayout());

        fetchButton = new JButton("Fetch API Questions");
        listModel = new DefaultListModel<>();
        questionList = new JList<>(listModel);

        // Setup the copyable status area
        statusArea = new JTextArea(2, 20); // 2 rows tall
        statusArea.setEditable(false);     // User can't type in it
        statusArea.setLineWrap(true);      // Wrap long errors
        statusArea.setText(" Ready.");
        statusScroll = new JScrollPane(statusArea); // Put it in a scroll pane

        add(fetchButton, BorderLayout.NORTH);
        add(new JScrollPane(questionList), BorderLayout.CENTER);
        add(statusScroll, BorderLayout.SOUTH); // Add the scroll pane, not the text area directly

        fetchButton.addActionListener(e -> {
            if (controller != null) {
                // Hardcoding "General" and 5 for now to prove it works
                controller.fetchQuestions("General", 5);
            }
        });
    }

    public void setController(CreateQuizController controller) {
        this.controller = controller;
    }

    public void showPreview(List<Question> questions) {
        listModel.clear();
        for (Question q : questions) {
            listModel.addElement(q);
        }
        // Changed to statusArea
        statusArea.setText("Success! Fetched " + questions.size() + " questions.");
    }

    public void showError(String error) {
        // Changed to statusArea
        statusArea.setText("Error: " + error);
    }

    public String getViewName() {
        return "create quiz";
    }
}