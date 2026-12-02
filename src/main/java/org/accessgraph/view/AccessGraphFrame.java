package org.accessgraph.view;

import org.accessgraph.interface_adapter.AppearanceGateway;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Desktop window; Swing components are constructed and updated on the event dispatch thread. */
public final class AccessGraphFrame extends JFrame {
    public AccessGraphFrame(AccessGraphPanel content) { this(content, null); }

    /**
     * Sets the light or dark appearance for everything built from here on. Call it before building the
     * panel the window will show, so that the panel is made in the right colours from the start.
     */
    public static void useAppearance(boolean dark) { Ui.setDark(dark); }

    /**
     * @param appearance says whether the system is set to a dark appearance; asked again whenever the window
     *                   comes to the front, so a change made in the system's settings is picked up. Null keeps
     *                   the appearance the window opened with.
     */
    public AccessGraphFrame(AccessGraphPanel content, AppearanceGateway appearance) {
        super("AccessGraph");
        Ui.install();
        if (appearance != null) {
            addWindowListener(new WindowAdapter() {
                @Override public void windowActivated(WindowEvent event) {
                    // Asking the system can take a moment, so it is not done on the thread that paints.
                    Thread asking = new Thread(() -> {
                        boolean dark = appearance.prefersDark();
                        SwingUtilities.invokeLater(() -> {
                            if (Ui.setDark(dark)) { content.appearanceChanged(); }
                        });
                    }, "accessgraph-appearance");
                    asking.setDaemon(true);
                    asking.start();
                }
            });
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(content);
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent event) { content.focusSignIn(); }
            @Override public void windowClosing(WindowEvent event) { content.close(); }
            @Override public void windowClosed(WindowEvent event) { content.close(); }
        });
        setMinimumSize(new Dimension(740, 520));
        setSize(1050, 700);
        setLocationRelativeTo(null);
    }
}
