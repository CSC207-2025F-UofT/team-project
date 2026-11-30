package trivia.view;

import trivia.entity.Question;
import trivia.entity.Quiz;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import trivia.interface_adapter.create_quiz.CreateQuizController;

/** Holds edits locally until the creator saves the entire quiz. */
public final class QuizEditor {
    private QuizEditor() { }

    public static void open(JFrame owner, Quiz original, CreateQuizController controller) {
        JTextField title = new JTextField(original == null ? "" : original.getTitle(), 28);
        List<Question> draft = new ArrayList<>();
        DefaultListModel<String> labels = new DefaultListModel<>();
        if (original != null) {
            for (int i = 0; i < original.getQuestionCount(); i++) {
                Question question = original.getQuestion(i);
                draft.add(question);
                labels.addElement(question.getQuestionText());
            }
        }
        JList<String> list = new JList<>(labels);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel("Quiz title "), BorderLayout.WEST);
        header.add(title);
        panel.add(header, BorderLayout.NORTH);
        panel.add(new JScrollPane(list));
        JButton add = new JButton("Add question");
        JButton edit = new JButton("Edit selected question");
        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(edit);
        JButton preview = new JButton("Preview");
        buttons.add(preview);
        preview.addActionListener(event -> preview(panel, title.getText(), draft));
        panel.add(buttons, BorderLayout.SOUTH);
        add.addActionListener(event -> {
            Question question = askQuestion(panel, null);
            if (question != null) {
                draft.add(question);
                labels.addElement(question.getQuestionText());
                list.setSelectedIndex(draft.size() - 1);
            }
        });
        edit.setEnabled(false);
        list.addListSelectionListener(event -> edit.setEnabled(list.getSelectedIndex() >= 0));
        edit.addActionListener(event -> {
            int index = list.getSelectedIndex();
            Question changed = askQuestion(panel, draft.get(index));
            if (changed != null) {
                draft.set(index, changed);
                labels.set(index, changed.getQuestionText());
            }
        });
        String id = original == null ? null : original.getId();
        while (JOptionPane.showOptionDialog(owner, panel, "Quiz editor",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"Save quiz", "Cancel"}, "Save quiz") == 0) {
            if (controller.save(id, title.getText(), draft)) {
                return;
            }
        }
    }

    private static void preview(Component owner, String title, List<Question> questions) {
        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(owner, "Add a question to preview your quiz.");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            text.append(i + 1).append(". ").append(question.getQuestionText()).append('\n');
            for (String choice : question.getAnswerChoices()) {
                text.append("   ○  ").append(choice).append('\n');
            }
            text.append('\n');
        }
        JTextArea page = new JTextArea(text.toString(), 16, 40);
        page.setEditable(false);
        page.setLineWrap(true);
        page.setWrapStyleWord(true);
        page.setCaretPosition(0);
        JOptionPane.showMessageDialog(owner, new JScrollPane(page),
                title.isBlank() ? "Untitled quiz preview" : "Preview — " + title,
                JOptionPane.PLAIN_MESSAGE);
    }

    private static Question askQuestion(Component owner, Question original) {
        JTextField prompt = new JTextField(original == null ? "" : original.getQuestionText());
        JTextArea choices = new JTextArea(6, 32);
        JTextField correct = new JTextField();
        if (original != null) {
            choices.setText(String.join("\n", original.getAnswerChoices()));
            correct.setText(String.valueOf(original.getCorrectAnswerIndex() + 1));
        }
        Object[] fields = {"Question", prompt, "Answer choices (one per line)",
                new JScrollPane(choices), "Correct choice number (starting at 1)", correct};
        while (JOptionPane.showConfirmDialog(owner, fields, "Question",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                int index = Integer.parseInt(correct.getText().strip()) - 1;
                return new Question(prompt.getText().strip(),
                        Arrays.asList(choices.getText().strip().split("\\R", -1)), index);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(owner, "Enter the number of the correct choice.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(owner, ex.getMessage());
            }
        }
        return null;
    }
}
