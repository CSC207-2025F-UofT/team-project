package view;

import adapters.browse.FilterForm;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;

/** The browse filter inputs. */
final class FilterPanel extends JPanel {
    private final JTextField categoryField = new JTextField(12);
    private final JComboBox<String> genderBox =
            new JComboBox<>(new String[] {"Any", "female", "male", "unisex"});
    private final JTextField minPriceField = new JTextField(6);
    private final JTextField maxPriceField = new JTextField(6);
    private final JButton applyButton = new JButton("Apply");

    FilterPanel(Runnable onApply) {
        super(new FlowLayout(FlowLayout.LEFT));
        add(new JLabel("Category"));
        add(categoryField);
        add(new JLabel("Gender"));
        add(genderBox);
        add(new JLabel("Min price"));
        add(minPriceField);
        add(new JLabel("Max price"));
        add(maxPriceField);
        add(applyButton);
        applyButton.addActionListener(event -> onApply.run());
        categoryField.addActionListener(event -> onApply.run());
        minPriceField.addActionListener(event -> onApply.run());
        maxPriceField.addActionListener(event -> onApply.run());
    }

    FilterForm getForm() {
        String gender = genderBox.getSelectedIndex() == 0
                ? "" : (String) genderBox.getSelectedItem();
        return new FilterForm(categoryField.getText(), gender,
                minPriceField.getText(), maxPriceField.getText());
    }

    void setApplyEnabled(boolean enabled) {
        applyButton.setEnabled(enabled);
    }
}
