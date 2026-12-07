package gui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * A scrollable window that can display Swing components,
 * automatically added left-aligned from top to bottom.
 *
 * The window is initially hidden until displayed using {@link #show()}
 */
public class DisplayWindow {

    private JFrame frame;
    private JPanel content;

    /**
     * Creates a display window with the specified title.
     *
     * @param title the title displayed in the window's title bar
     */
    DisplayWindow(String title) {
        runOnEdt(() -> {
            frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setMinimumSize(new Dimension(400, 300));
            frame.setLocationByPlatform(true);

            content = new JPanel();
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            frame.setContentPane(new JScrollPane(content));
        });
    }

    /**
     * Adds a Java Swing component to the window's content area.
     *
     * @param component the Swing component to add
     */
    public void addComponent(JComponent component) {
        runOnEdt(() -> {
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(component);
            content.add(Box.createVerticalStrut(10));

            content.revalidate();
            content.repaint();
        });
    }

    /**
     * Makes the window visible.
     */
    public void show() {
        runOnEdt(() -> frame.setVisible(true));
    }

    /**
     * Closes and disposes of the window.
     */
    public void dispose() {
        runOnEdt(() -> frame.dispose());
    }

    /**
     * Registers an action to execute (on the Swing EDT) when the window is closed.
     * @param action the action to execute
     */
    void onClose(Runnable action) {
        runOnEdt(() -> frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                action.run();
            }
        }));
    }

    /**
     * Executes an action on the Swing Event Dispatch Thread (EDT).
     * Will wait for the EDT, and error if interrupted or otherwise fails
     *
     * @param action the action to execute
     * @throws IllegalStateException if cross-thread execution fails
     */
    protected static void runOnEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            return;
        }

        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
    }
}
