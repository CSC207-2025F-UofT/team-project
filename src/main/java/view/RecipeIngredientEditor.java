package view;

import interface_adapter.generate_meal.GenerateMealViewModel.IngredientDetails;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Edits the original portion and nutrition reference for a single recipe ingredient. */
final class RecipeIngredientEditor extends JPanel {
    private final List<JTextField> fields = new ArrayList<>();
    private final JLabel ingredient = new JLabel();
    private final JLabel message = new JLabel(" ");
    private final JButton apply = new JButton("Apply correction");
    private Consumer<List<String>> onApply;

    RecipeIngredientEditor(Runnable cancelEdit) {
        super(new BorderLayout(0, 4));
        setBorder(BorderFactory.createTitledBorder("Correct ingredient"));
        JPanel inputs = new JPanel(new GridLayout(2, 5, 6, 2));
        for (String label : List.of("Original weight (g)", "kcal / 100 g", "Protein / 100 g",
                "Carbs / 100 g", "Fat / 100 g")) {
            JTextField field = new JTextField(8);
            JLabel inputLabel = new JLabel(label);
            inputLabel.setLabelFor(field);
            inputs.add(inputLabel);
            fields.add(field);
            field.addActionListener(event -> apply.doClick(0));
        }
        fields.forEach(inputs::add);
        apply.addActionListener(event -> {
            List<String> values = new ArrayList<>();
            fields.forEach(field -> values.add(field.getText()));
            onApply.accept(values);
        });
        JButton cancel = new JButton("Cancel correction");
        cancel.addActionListener(event -> {
            setVisible(false);
            cancelEdit.run();
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEADING));
        buttons.add(apply);
        buttons.add(cancel);
        buttons.add(message);
        add(ingredient, BorderLayout.NORTH);
        add(inputs, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setVisible(false);
    }

    void open(String name, IngredientDetails details, Consumer<List<String>> onApply) {
        this.onApply = onApply;
        ingredient.setText(name + " · Original measure " + (details.measure.isBlank() ? "unavailable" : details.measure));
        message.setText("Leave unknown fields blank.");
        for (int index = 0; index < fields.size(); index++) {
            fields.get(index).setText(details.inputs.get(index));
        }
        setVisible(true);
        fields.get(0).requestFocusInWindow();
    }

    void showError(String error) {
        message.setText(error);
    }
}
