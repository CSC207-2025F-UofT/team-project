package app;

import frameworks_and_drivers.view.CalendarView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;

/** Starts the QuercusPro desktop application. */
public class Main {

    /**
     * Opens the calendar window on the Swing event thread.
     *
     * @param args command-line arguments (currently unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("QuercusPro");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new CalendarView().getGrid());
            frame.setMinimumSize(new Dimension(900, 700));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
