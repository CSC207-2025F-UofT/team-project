package view;

import adapters.ViewManagerModel;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Shows one view at a time, switching when the {@link ViewManagerModel} changes.
 * The first view added is shown until then.
 */
public final class ViewManager extends JPanel implements PropertyChangeListener {
    private final CardLayout cardLayout = new CardLayout();

    public ViewManager(ViewManagerModel viewManagerModel) {
        setLayout(cardLayout);
        viewManagerModel.addPropertyChangeListener(this);
    }

    public void addView(String viewName, JComponent view) {
        add(view, viewName);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        String viewName = (String) event.getNewValue();
        SwingUtilities.invokeLater(() -> cardLayout.show(this, viewName));
    }
}
