package gui;

/**
 * Provides static methods for creating and deleting GUI windows.
 */
public class GUI {

    /**
     * Prevents instantiation of this class.
     */
    private GUI() {
    }

    /**
     * Creates a new, empty display window.
     *
     * @param title the title displayed in the window's title bar
     * @return a newly created display window
     */
    public static DisplayWindow createWindow(String title) {
        return new DisplayWindow(title);
    }

    /**
     * Creates a new window displaying hardware usage metrics.
     *
     * @return a newly created hardware usage window
     */
    public static HardwareWindow createHardwareWindow() {
        return new HardwareWindow();
    }

    /**
     * Closes and disposes of the specified window, if it exists.
     *
     * @param window the window to close
     */
    public static void deleteWindow(DisplayWindow window) {
        if (window != null) {
            window.dispose();
        }
    }
}
