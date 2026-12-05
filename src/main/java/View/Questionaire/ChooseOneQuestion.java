package View.Questionaire;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChooseOneQuestion implements QuestionInterface<String> {

    private static final String PLACEHOLDER = "-- Select an option --";

    private final String id;
    private final String prompt;
    private final boolean required;
    private final JComboBox<String> comboBox;

    public ChooseOneQuestion(String id, String prompt, List<String> options, boolean required) {
        this.id = id;
        this.prompt = prompt;
        this.required = required;


        this.comboBox = new JComboBox<>();
        this.comboBox.addItem(PLACEHOLDER);
        for (String option : options) {
            this.comboBox.addItem(option);
        }
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getPrompt() {
        return prompt;
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    @Override
    public String getAnswer() {
        String selected = (String) comboBox.getSelectedItem();
        if (selected == null || selected.equals(PLACEHOLDER)) {
            return null;
        }
        return selected;
    }

    @Override
    public void setAnswer(String answer) {
        if (answer == null) {
            comboBox.setSelectedItem(PLACEHOLDER);
        } else {
            comboBox.setSelectedItem(answer);
        }
    }

    @Override
    public boolean isValid() {
        return !required || isAnswered();
    }

    @Override
    public JPanel renderComponent() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel(prompt + (required ? " *" : "")), BorderLayout.NORTH);
        panel.add(comboBox, BorderLayout.CENTER);

        return panel;
    }
}

