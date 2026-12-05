package view;

import adapters.browse.FilterForm;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** The browse filter inputs: a semantic search box, up to three colors, gender and price. */
final class FilterPanel extends JPanel {
    private static final int COLOR_SLOTS = 3;

    private final JTextField searchField = new JTextField(36);
    private final JComboBox<String> genderBox =
            new JComboBox<>(new String[] {"Any", "female", "male", "unisex"});
    private final JTextField minPriceField = new JTextField(6);
    private final JTextField maxPriceField = new JTextField(6);
    private final JButton applyButton = new JButton("Search");
    private final List<ColorSlot> colorSlots = new ArrayList<>();

    FilterPanel(Runnable onApply) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField.setToolTipText("Describe what you want, e.g. \"cozy oversized knit sweater\"");
        searchRow.add(new JLabel("Search"));
        searchRow.add(searchField);
        searchRow.add(applyButton);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterRow.add(new JLabel("Colors"));
        for (int index = 0; index < COLOR_SLOTS; index++) {
            ColorSlot slot = new ColorSlot(index + 1);
            colorSlots.add(slot);
            filterRow.add(slot);
        }
        JButton clearColorsButton = new JButton("Clear colors");
        clearColorsButton.addActionListener(event -> {
            for (ColorSlot slot : colorSlots) {
                slot.setColor(null);
            }
        });
        filterRow.add(clearColorsButton);
        filterRow.add(new JLabel("Gender"));
        filterRow.add(genderBox);
        filterRow.add(new JLabel("Min price"));
        filterRow.add(minPriceField);
        filterRow.add(new JLabel("Max price"));
        filterRow.add(maxPriceField);

        add(searchRow);
        add(filterRow);
        applyButton.addActionListener(event -> onApply.run());
        searchField.addActionListener(event -> onApply.run());
        minPriceField.addActionListener(event -> onApply.run());
        maxPriceField.addActionListener(event -> onApply.run());
    }

    FilterForm getForm() {
        String gender = genderBox.getSelectedIndex() == 0
                ? "" : (String) genderBox.getSelectedItem();
        List<String> colors = new ArrayList<>();
        for (ColorSlot slot : colorSlots) {
            if (slot.getColor() != null) {
                colors.add(toHex(slot.getColor()));
            }
        }
        return new FilterForm(searchField.getText(), colors, gender,
                minPriceField.getText(), maxPriceField.getText());
    }

    void setApplyEnabled(boolean enabled) {
        applyButton.setEnabled(enabled);
    }

    static String toHex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xffffff);
    }

    /** A swatch button that opens a color chooser; empty until a color is picked. */
    private static final class ColorSlot extends JButton {
        private final int number;
        private Color color;

        ColorSlot(int number) {
            this.number = number;
            setPreferredSize(new Dimension(56, 26));
            setFocusPainted(false);
            setColor(null);
            addActionListener(event -> {
                Color chosen = JColorChooser.showDialog(
                        this, "Choose color " + number, color == null ? Color.WHITE : color);
                if (chosen != null) {
                    setColor(chosen);
                }
            });
        }

        Color getColor() {
            return color;
        }

        void setColor(Color color) {
            this.color = color;
            if (color == null) {
                setText("+");
                setBackground(null);
                setOpaque(false);
                setBorder(UIManager.getBorder("Button.border"));
                setToolTipText("Pick color " + number);
            } else {
                setText("");
                setBackground(color);
                setOpaque(true);
                setBorder(BorderFactory.createLineBorder(Color.GRAY));
                setToolTipText("Color " + number + ": " + toHex(color) + " (click to change)");
            }
        }
    }
}
