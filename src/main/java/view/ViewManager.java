package view;

import java.awt.CardLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JPanel;

import interface_adapter.ViewManagerModel;

/**
 * Switches between views (cards) whenever the ViewManagerModel's state changes.
 */
public class ViewManager implements PropertyChangeListener {
  private final CardLayout cardLayout;
  private final JPanel views;

  /**
   * Creates the view manager and starts listening for view changes.
   * @param views the panel that holds every view as a card
   * @param cardLayout the layout of that panel, used to show one card at a time
   * @param viewManagerModel the model whose state names the view to show
   */
  public ViewManager(JPanel views, CardLayout cardLayout, ViewManagerModel viewManagerModel) {
    this.views = views;
    this.cardLayout = cardLayout;
    viewManagerModel.addPropertyChangeListener(this);
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    if ("state".equals(evt.getPropertyName())) {
      final String viewName = (String) evt.getNewValue();
      cardLayout.show(views, viewName);
    }
  }
}