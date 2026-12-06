package view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

/**
 * The shared layout of the login and signup screens: a centred card with a brand line, a
 * title, stacked labelled fields, a full-width main button and a link to the other screen.
 */
final class AuthForm {
    private static final int CARD_WIDTH = 340;

    private final JPanel card = new RoundedPanel(null, Theme.RADIUS + 4);

    AuthForm(String title, String subtitle) {
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(32, 32, 28, 32));

        addRow(new Wordmark(20));
        card.add(Box.createVerticalStrut(18));
        addRow(Theme.title(title));
        card.add(Box.createVerticalStrut(4));
        addRow(Theme.caption(subtitle));
        card.add(Box.createVerticalStrut(22));
    }

    /** Adds a label with its field underneath. */
    void addField(String label, JTextField field) {
        JLabel caption = Theme.caption(label);
        caption.setForeground(Theme.TEXT);
        addRow(caption);
        card.add(Box.createVerticalStrut(6));
        Theme.field(field);
        stretch(field);
        addRow(field);
        card.add(Box.createVerticalStrut(14));
    }

    /** Adds the full-width main button and, below it, a link to the other screen. */
    void addActions(JButton primary, String switchPrompt, JButton switchButton) {
        card.add(Box.createVerticalStrut(6));
        Theme.primary(primary);
        stretch(primary);
        addRow(primary);
        card.add(Box.createVerticalStrut(14));

        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        switchRow.setOpaque(false);
        switchRow.add(Theme.caption(switchPrompt));
        Theme.link(switchButton);
        switchRow.add(switchButton);
        stretch(switchRow);
        addRow(switchRow);
    }

    /** Puts the card in the middle of the given panel. */
    void installIn(JPanel page) {
        page.setLayout(new GridBagLayout());
        page.setBackground(Theme.BACKGROUND);
        page.add(card);
    }

    private void addRow(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(component);
    }

    private static void stretch(JComponent component) {
        Dimension preferred = component.getPreferredSize();
        component.setPreferredSize(new Dimension(CARD_WIDTH, preferred.height));
        component.setMaximumSize(new Dimension(CARD_WIDTH, preferred.height));
    }
}
