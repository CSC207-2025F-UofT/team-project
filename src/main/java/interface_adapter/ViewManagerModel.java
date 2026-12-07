package interface_adapter;

/**
 * Holds the name of the view currently on screen. Presenters set it to
 * switch screens; the ViewManager listens and flips its CardLayout.
 */
public class ViewManagerModel extends ViewModel<String> {

    public ViewManagerModel() {
        super("view manager");
        setState("");
    }

    /** Switches to the screen with this name. */
    public void show(String viewName) {
        setState(viewName);
        firePropertyChanged();
    }
}
