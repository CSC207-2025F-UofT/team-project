package gui;

public class GUI {

    private GUI() {}

    public static DisplayWindow createWindow(String title) {
        return new DisplayWindow(title);
    }

    public static void deleteWindow(DisplayWindow window) {
        if (window != null) {
            window.dispose();
        }
    }
}