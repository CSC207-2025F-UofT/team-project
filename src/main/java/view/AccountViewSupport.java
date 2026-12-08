package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Shared presentation helpers for the account screens.
 */
final class AccountViewSupport {
    private AccountViewSupport() {
    }

    static JPanel form(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(heading);
        panel.add(Box.createVerticalStrut(10));
        JLabel description = new JLabel(subtitle);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(description);
        panel.add(Box.createVerticalStrut(22));
        return panel;
    }

    static void field(JPanel panel, String label, JTextField field, String name) {
        JLabel heading = new JLabel(label);
        heading.setLabelFor(field);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setName(name);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    static void footer(JPanel panel, JLabel error, JButton... buttons) {
        error.setName("error");
        error.setForeground(new Color(155, 35, 35));
        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        error.setPreferredSize(new Dimension(490, 45));
        error.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        panel.add(error);
        panel.add(Box.createVerticalStrut(10));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JButton button : buttons) {
            actions.add(button);
        }
        panel.add(actions);
        panel.add(Box.createVerticalGlue());
    }

    static void showError(JLabel label, String error) {
        label.setText(error == null ? " " : "<html>" + error + "</html>");
    }

    static void run(JLabel error, Runnable action, JComponent... controls) {
        for (JComponent control : controls) {
            control.setEnabled(false);
        }
        showError(error, null);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                action.run();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(error, "The operation was interrupted. Please try again.");
                } catch (ExecutionException exception) {
                    showError(error, "The operation could not be completed. Please try again.");
                } finally {
                    for (JComponent control : controls) {
                        control.setEnabled(true);
                    }
                }
            }
        }.execute();
    }
}
