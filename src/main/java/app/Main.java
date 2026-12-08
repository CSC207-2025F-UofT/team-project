package app;

import javax.swing.SwingUtilities;

/** Starts the QuercusPro desktop application. */
public class Main {

    /**
     * Opens the SQLite-backed calendar workspace on the Swing event thread.
     *
     * @param args command-line arguments (currently unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(QuercusProApplication::start);
    }
}
