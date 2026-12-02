package view;

import interface_adapter.ViewManagerModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Map;

/**
 * Shows whichever screen ViewManagerModel names. All screens are stacked in one
 *  window like a deck of cards; only the one on top is visible.
 */
public class ViewManager implements PropertyChangeListener {
    private final CardLayout cardLayout;
    private final JPanel views;
    private final Map<String, Dimension> windowSizes;

    /**
     * Starts listening for screen changes.
     *
     * @param views the panel holding every screen
     * @param cardLayout that panel's layout
     * @param viewManagerModel says which screen to show
     */
    public ViewManager(JPanel views, CardLayout cardLayout, ViewManagerModel viewManagerModel,
                       Map<String, Dimension> windowSizes) {
        this.views = views;
        this.cardLayout = cardLayout;
        this.windowSizes = windowSizes;
        viewManagerModel.addPropertyChangeListener(this);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("state".equals(evt.getPropertyName())) {
            String viewName = (String) evt.getNewValue();
            cardLayout.show(views, viewName);

            Window window = SwingUtilities.getWindowAncestor(views);
            if (window != null) {
                Dimension size = windowSizes.getOrDefault(
                        viewName, new Dimension(760, 800));
                window.setMinimumSize(size);
                window.setSize(size);
            }
        }
    }
}
