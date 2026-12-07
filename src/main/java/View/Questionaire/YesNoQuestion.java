package View.Questionaire;

import javax.swing.*;
import java.awt.*;

public class YesNoQuestion implements QuestionInterface<Boolean> {

    private final String id;
    private final String prompt;
    private final boolean required;
    private final JRadioButton trueButton = new JRadioButton("True");
    private final JRadioButton falseButton = new JRadioButton("False");
    private final ButtonGroup group = new ButtonGroup();

    public YesNoQuestion(String id, String prompt, boolean required) {
            this.id = id;
            this.prompt = prompt;
            this.required = required;

            group.add(trueButton);
            group.add(falseButton);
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
        public Boolean getAnswer() {
            if (trueButton.isSelected()) {
                return Boolean.TRUE;
            }
            if (falseButton.isSelected()) {
                return Boolean.FALSE;
            }
            return null; // Neither option selected yet
        }

        @Override
        public void setAnswer(Boolean answer) {
            if (answer == null) {
                group.clearSelection();
            } else if (answer) {
                trueButton.setSelected(true);
            } else {
                falseButton.setSelected(true);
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

            JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
            optionsPanel.add(trueButton);
            optionsPanel.add(falseButton);

            panel.add(optionsPanel, BorderLayout.CENTER);
            return panel;
        }
    }
