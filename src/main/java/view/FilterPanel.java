package view;

import adapters.browse.FilterForm;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/** The browse filter inputs: a semantic search box, up to three colors, gender and price. */
final class FilterPanel extends JPanel {
    private static final int COLOR_SLOTS = 3;

    private final JTextField searchField = Theme.field(new HintTextField(
            "Describe what you want, e.g. \"cozy oversized knit sweater\"", 40));
    private final JComboBox<String> genderBox =
            new JComboBox<>(new String[] {"Any", "female", "male"});
    private final JTextField minPriceField = Theme.field(new HintTextField("Min", 5));
    private final JTextField maxPriceField = Theme.field(new HintTextField("Max", 5));
    private final JButton applyButton = Theme.primaryButton("Search");
    private final List<ColorSlot> colorSlots = new ArrayList<>();

    FilterPanel(Runnable onApply) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        // The bar it sits on paints the background, so that it can fade.
        setOpaque(false);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 18, 10, 18)));

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchField.setToolTipText("Describe what you want, e.g. \"cozy oversized knit sweater\"");
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(applyButton, BorderLayout.EAST);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterRow.setOpaque(false);
        filterRow.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        filterRow.add(Theme.caption("Colors"));
        for (int index = 0; index < COLOR_SLOTS; index++) {
            ColorSlot slot = new ColorSlot(index + 1);
            colorSlots.add(slot);
            filterRow.add(slot);
        }
        JButton clearColorsButton = Theme.link(new JButton("Clear"));
        clearColorsButton.setToolTipText("Clear colors");
        clearColorsButton.addActionListener(event -> {
            for (ColorSlot slot : colorSlots) {
                slot.setColor(null);
            }
        });
        filterRow.add(clearColorsButton);
        filterRow.add(Box.createHorizontalStrut(14));
        filterRow.add(Theme.caption("Gender"));
        genderBox.setFont(Theme.font(java.awt.Font.PLAIN, 13));
        filterRow.add(genderBox);
        filterRow.add(Box.createHorizontalStrut(14));
        filterRow.add(Theme.caption("Price"));
        filterRow.add(minPriceField);
        filterRow.add(Theme.caption("\u2013"));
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

    /** Empties the search box and resets every filter to its default. */
    void clear() {
        searchField.setText("");
        for (ColorSlot slot : colorSlots) {
            slot.setColor(null);
        }
        genderBox.setSelectedIndex(0);
        minPriceField.setText("");
        maxPriceField.setText("");
    }

    void setApplyEnabled(boolean enabled) {
        applyButton.setEnabled(enabled);
    }

    static String toHex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xffffff);
    }

    /** A round swatch button that opens a color chooser; dashed and empty until a color is picked. */
    private static final class ColorSlot extends JButton {
        private static final int SIZE = 28;
        private final int number;
        private Color color;

        ColorSlot(int number) {
            this.number = number;
            Dimension size = new Dimension(SIZE, SIZE);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
            setToolTipText(color == null
                    ? "Pick color " + number
                    : "Color " + number + ": " + toHex(color) + " (click to change)");
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int diameter = Math.min(getWidth(), getHeight()) - 2;
                int x = (getWidth() - diameter) / 2;
                int y = (getHeight() - diameter) / 2;
                if (color == null) {
                    g.setColor(getModel().isRollover() ? Theme.BRAND : Theme.BORDER_HOVER);
                    g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND, 1f, new float[] {3f, 3f}, 0f));
                    g.drawOval(x, y, diameter, diameter);
                    g.setColor(Theme.MUTED);
                    g.setStroke(new BasicStroke(1.5f));
                    int centreX = getWidth() / 2;
                    int centreY = getHeight() / 2;
                    g.drawLine(centreX - 4, centreY, centreX + 4, centreY);
                    g.drawLine(centreX, centreY - 4, centreX, centreY + 4);
                } else {
                    g.setColor(color);
                    g.fillOval(x, y, diameter, diameter);
                    g.setColor(getModel().isRollover() ? Theme.BRAND : Theme.BORDER_HOVER);
                    g.drawOval(x, y, diameter, diameter);
                }
            } finally {
                g.dispose();
            }
        }
    }
}
