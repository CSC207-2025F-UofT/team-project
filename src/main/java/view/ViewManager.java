package view;

import interface_adapters.ViewManagerModel;
import interface_adapters.ViewManagerModelListener;

import javax.swing.*;
import java.awt.*;

/**
 * The View Manager for the program. It listens for property change events
 * in the ViewManagerModel and updates which View should be visible.
 */
public class ViewManager implements ViewManagerModelListener {
  private final CardLayout cardLayout;
  private final JPanel views;
  private final ViewManagerModel viewManagerModel;

  /**
   * Constructs a ViewManager.
   *
   * @param views the panel containing the application's views
   * @param cardLayout the layout used to switch between views
   * @param viewManagerModel the model that stores the name of the current view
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

