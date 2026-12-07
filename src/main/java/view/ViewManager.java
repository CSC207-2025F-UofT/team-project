package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import java.awt.CardLayout;
import javax.swing.JPanel;

/**
 * The View Manager for the program. It listens for property change events in the ViewManagerModel
 * and updates which View should be visible.
 */
public class ViewManager implements ViewManagerModelListener {
  private final CardLayout cardLayout;
  private final JPanel views;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates the view manager and registers it as a listener on the model.
   *
   * @param views the panel holding every view
   * @param cardLayout the layout used to switch between views
   * @param viewManagerModel the model that says which view is active
   */
  public ViewManager(JPanel views, CardLayout cardLayout, ViewManagerModel viewManagerModel) {
    this.views = views;
    this.cardLayout = cardLayout;
    this.viewManagerModel = viewManagerModel;
    this.viewManagerModel.addListener(this);
  }

  @Override
  public void viewChanged() {
    cardLayout.show(views, viewManagerModel.getCurrentViewName());
  }
}
