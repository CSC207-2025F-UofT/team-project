package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Objects;
import java.util.function.Supplier;

public final class RoamlyFormDialog {

    private static final Color PURPLE = new Color(105, 91, 190);
    private static final Color DARK = new Color(36, 42, 58);
    private static final Color MUTED = new Color(92, 99, 118);
    private static final Color LAVENDER = new Color(241, 237, 251);
    private static final Color OUTLINE = new Color(225, 228, 238);

    private RoamlyFormDialog() {
    }

    public static boolean show(
            Component parent,
            String title,
            String subtitle,
            String submitText,
            String[] labels,
            JComponent[] fields) {

        return show(parent, title, subtitle, submitText,
                labels, fields, () -> null);
    }

    public static boolean show(
            Component parent,
            String title,
            String subtitle,
            String submitText,
            String[] labels,
            JComponent[] fields,
            Supplier<String> validator) {

        if (labels.length != fields.length) {
            throw new IllegalArgumentException(
                    "Labels and fields must match.");
        }

        Window owner = SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
                owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(
                WindowConstants.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Lavender header
        JPanel header = new JPanel();
        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(LAVENDER);
        header.setBorder(
                new EmptyBorder(24, 30, 24, 30));

        JLabel heading = new JLabel(title);
        heading.setFont(
                new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(DARK);

        JLabel description = new JLabel(subtitle);
        description.setFont(
                new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(MUTED);

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(heading);
        header.add(Box.createVerticalStrut(7));
        header.add(description);

        root.add(header, BorderLayout.NORTH);

        // Main form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(
                new EmptyBorder(22, 30, 22, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 6, 9, 12);
        gbc.anchor = GridBagConstraints.WEST;

        for (int i = 0; i < labels.length; i++) {

            JLabel fieldLabel = new JLabel(labels[i]);
            fieldLabel.setFont(
                    new Font("SansSerif", Font.BOLD, 14));
            fieldLabel.setForeground(DARK);

            JComponent field = fields[i];
            field.setFont(
                    new Font("SansSerif", Font.PLAIN, 14));

            field.setPreferredSize(new Dimension(330, 40));

            if (field instanceof JTextField) {
                field.setBackground(Color.WHITE);
                field.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(OUTLINE),
                                new EmptyBorder(7, 12, 7, 12)));
            }

            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            form.add(fieldLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            form.add(field, gbc);
        }

        root.add(form, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 16));
        footer.setBackground(LAVENDER);
        footer.setBorder(
                new EmptyBorder(0, 20, 2, 24));

        JButton cancelButton = new JButton("Cancel");
        styleButton(cancelButton, false);

        JButton submitButton = new JButton(submitText);
        styleButton(submitButton, true);

        final boolean[] confirmed = {false};

        cancelButton.addActionListener(e -> dialog.dispose());

        submitButton.addActionListener(e -> {

            String error;
            try {
                error = validator == null ? null : validator.get();
            } catch (RuntimeException ex) {
                error = "Please check your input values.";
            }

            if (error != null && !error.trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        dialog,
                        error,
                        "Check Your Input",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            confirmed[0] = true;
            dialog.dispose();
        });

        footer.add(cancelButton);
        footer.add(submitButton);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(submitButton);

        // Escape closes dialog without saving
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.pack();
        dialog.setMinimumSize(new Dimension(610,
                dialog.getPreferredSize().height));
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return confirmed[0];
    }

    private static void styleButton(
            JButton button, boolean primary) {

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFont(
                new Font("SansSerif", Font.BOLD, 14));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(true);

        button.setBackground(primary ? PURPLE : Color.WHITE);
        button.setForeground(primary ? Color.WHITE : PURPLE);

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PURPLE),
                        new EmptyBorder(10, 22, 10, 22)));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
