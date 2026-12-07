package frameworks.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Small helpers so every screen looks the same.
 */
final class FormUtils {
    static final Color ERROR_COLOR = new Color(190, 30, 30);
    static final Color NOTICE_COLOR = new Color(30, 130, 60);
    static final Color LINK_COLOR = new Color(40, 100, 200);

    static final Font AUTH_TITLE_FONT = new Font("SansSerif", Font.BOLD, 26);
    static final Font AUTH_SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 14);
    static final Font AUTH_LABEL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    static final Font AUTH_FIELD_FONT = new Font("SansSerif", Font.PLAIN, 15);
    static final Font AUTH_BUTTON_FONT = new Font("SansSerif", Font.BOLD, 15);
    static final Font AUTH_SMALL_FONT = new Font("SansSerif", Font.PLAIN, 13);

    /** Width shared by every field and the main button on the login/signup forms. */
    static final int AUTH_FORM_WIDTH = 300;

    private FormUtils() {
    }

    /** A vertical panel with some padding around it. */
    static JPanel verticalPanel() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        return panel;
    }

    static JLabel title(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    /** One "label: [field]" row. */
    static JPanel row(String labelText, JComponent field) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        final JLabel label = new JLabel(labelText);
        label.setLabelFor(field);
        row.add(label);
        row.add(field);
        return row;
    }

    /** A centered row of buttons or links. */
    static JPanel centered(JComponent... components) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER));
        for (JComponent c : components) {
            row.add(c);
        }
        return row;
    }

    /** A label used for error / notice messages; empty until there is something to show. */
    static JLabel messageLabel() {
        final JLabel label = new JLabel(" ");
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    /** Shows an error in red, otherwise a notice in green, otherwise nothing. */
    static void showMessage(JLabel label, String error, String notice) {
        if (error != null) {
            label.setForeground(ERROR_COLOR);
            label.setText(error);
        }
        else if (notice != null) {
            label.setForeground(NOTICE_COLOR);
            label.setText(notice);
        }
        else {
            label.setText(" ");
        }
    }

    // ---------- Helpers for the login / signup screens ----------

    /** A compact vertical form that sits in the middle of the window. */
    static JPanel authForm() {
        final JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return form;
    }

    /** Wraps the form so it stays centered (horizontally and vertically) at any window size. */
    static JPanel centerOnPage(JComponent form) {
        final JPanel page = new JPanel(new GridBagLayout());
        page.add(form);
        return page;
    }

    static JLabel authTitle(String text) {
        final JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(AUTH_TITLE_FONT);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    static JLabel authSubtitle(String text) {
        final JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(AUTH_SUBTITLE_FONT);
        label.setForeground(Color.GRAY);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    /** A label stacked above its field, both the same width, so every row lines up. */
    static JPanel authField(String labelText, JComponent field) {
        final JPanel block = new JPanel();
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel label = new JLabel(labelText);
        label.setFont(AUTH_LABEL_FONT);
        label.setLabelFor(field);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(AUTH_FIELD_FONT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        final Dimension size = new Dimension(AUTH_FORM_WIDTH, 34);
        field.setPreferredSize(size);
        field.setMaximumSize(size);

        block.add(label);
        block.add(Box.createVerticalStrut(4));
        block.add(field);
        block.setMaximumSize(new Dimension(AUTH_FORM_WIDTH, block.getPreferredSize().height));
        return block;
    }

    /** The main action button (Sign up / Login): full form width, bold text. */
    static JButton primaryButton(String text) {
        final JButton button = new JButton(text);
        button.setFont(AUTH_BUTTON_FONT);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        final Dimension size = new Dimension(AUTH_FORM_WIDTH, 38);
        button.setPreferredSize(size);
        button.setMaximumSize(size);
        return button;
    }

    /** A button that looks like a text link. */
    static JButton linkButton(String text) {
        final JButton button = new JButton(text);
        button.setFont(AUTH_SMALL_FONT);
        button.setForeground(LINK_COLOR);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    /** A small secondary button (Back). */
    static JButton secondaryButton(String text) {
        final JButton button = new JButton(text);
        button.setFont(AUTH_SMALL_FONT);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    /** Error / notice label for the auth forms. */
    static JLabel authMessageLabel() {
        final JLabel label = new JLabel(" ", SwingConstants.CENTER);
        label.setFont(AUTH_SMALL_FONT);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    static Component gap(int height) {
        return Box.createVerticalStrut(height);
    }
}
