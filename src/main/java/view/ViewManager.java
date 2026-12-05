package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import java.awt.CardLayout;
import javax.swing.JPanel;

/**
 * Manages switching between views in a {@link CardLayout} when {@link ViewManagerModel} changes.
 */
public class ViewManager implements ViewManagerModelListener {
  private final CardLayout cardLayout;
  private final JPanel views;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates a view manager and registers it as a listener on the given model.
   *
   * @param views the container panel holding all views
   * @param cardLayout the card layout controlling which view is shown
   * @param viewManagerModel the model tracking the active view name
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
