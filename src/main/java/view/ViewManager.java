package view;

import interface_adapter.ViewManagerModel;
import java.awt.CardLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JPanel;

/**
 * The View Manager for the program. It listens for property change events
 * in the ViewManagerModel and updates which View should be visible.
 */
public class ViewManager implements PropertyChangeListener {

  private final JPanel views;
  private final CardLayout cardLayout;
  private final ViewManagerModel viewManagerModel;

  /**
   * Constructs the view manager.
   *
   * @param views the panel holding every screen under a CardLayout
   * @param cardLayout the layout used to switch screens
   * @param viewManagerModel reports which screen should be showing
   */
  public ViewManager(JPanel views, CardLayout cardLayout,
                     ViewManagerModel viewManagerModel) {
    this.views = views;
    this.cardLayout = cardLayout;
    this.viewManagerModel = viewManagerModel;
    this.viewManagerModel.addPropertyChangeListener(this);
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    if ("state".equals(event.getPropertyName())) {
      cardLayout.show(views, viewManagerModel.getState());
    }
  }
}