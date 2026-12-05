package view;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;

/** Helpers for screens laid out in sections (Profile, Account Settings). */
final class Sections {

    private Sections() {}

    /**
     * Makes a section heading: a bold label followed by a line across the screen.
     *
     * @param text the heading text
     * @return the heading panel
     */
    static JPanel header(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));

        final JPanel header = new JPanel(new GridBagLayout());
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.insets = new Insets(0, 0, 0, 8);
        header.add(label, labelConstraints);

        final GridBagConstraints lineConstraints = new GridBagConstraints();
        lineConstraints.gridx = 1;
        lineConstraints.weightx = 1;
        lineConstraints.fill = GridBagConstraints.HORIZONTAL;
        header.add(new JSeparator(), lineConstraints);

        return noStretch(header);
    }

    /**
     * Stops BoxLayout from stretching a panel taller than it needs to be, so the sections stay
     * together at the top when the window is big.
     *
     * @param panel the panel
     * @return the same panel
     */
    static JPanel noStretch(JPanel panel) {
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }
}
