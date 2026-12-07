package app;

import view.Theme;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Starts the app, or shows a friendly message if it cannot start. */
public final class Main {
    static final String TITLE = "Could not start";
    static final String CONNECTION_FAILED = "Could not connect to the product database.\n"
            + "Check your internet connection and try again.";

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            JFrame frame;
            try {
                frame = new AppBuilder().build();
            } catch (MissingConfigurationException exception) {
                showStartupError(missingConfigurationMessage(exception));
                return;
            } catch (RuntimeException exception) {
                // Details go to the console for the team; the user gets a plain message.
                exception.printStackTrace();
                showStartupError(CONNECTION_FAILED);
                return;
            }
            frame.setVisible(true);
        });
    }

    static String missingConfigurationMessage(MissingConfigurationException exception) {
        return "The app is not set up yet. Set these environment variables and restart:\n"
                + String.join("\n", exception.getMissingVariables());
    }

    private static void showStartupError(String message) {
        JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }
}
