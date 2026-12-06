package view;

import interfaceadapter.ViewManagerModel;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.FocusTraversalPolicy;
import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Shows whichever screen the {@link ViewManagerModel} names, using a {@link CardLayout}.
 *
 * <p>Presenters may switch screens from a background thread (login and sign-up run there), so
 * the switch itself is always done on the Swing thread. Callers on another thread wait for it,
 * so the new screen is showing as soon as the call returns.
 */
public class ViewManager implements PropertyChangeListener {

  private final JPanel views;
  private final CardLayout cardLayout;

  /**
   * Starts listening to the model.
   *
   * @param views the panel holding one card per screen
   * @param cardLayout the layout of {@code views}
   * @param viewManagerModel the model naming the screen to show
   */
  public ViewManager(JPanel views, CardLayout cardLayout, ViewManagerModel viewManagerModel) {
    this.views = views;
    this.cardLayout = cardLayout;
    viewManagerModel.addPropertyChangeListener(this);
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    if (!"state".equals(evt.getPropertyName())) {
      return;
    }
    String viewName = (String) evt.getNewValue();
    if (SwingUtilities.isEventDispatchThread()) {
      show(viewName);
      return;
    }
    try {
      SwingUtilities.invokeAndWait(() -> show(viewName));
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (InvocationTargetException e) {
      throw new IllegalStateException("Could not show screen " + viewName, e.getCause());
    }
  }

  private void show(String viewName) {
    cardLayout.show(views, viewName);
    // Later, so a screen that resets itself when opened (the trade ticket shows its form
    // again) has done so first
    SwingUtilities.invokeLater(() -> focusFirstControl(viewName));
  }

  /**
   * Puts the keyboard focus on the screen's own first control, such as Search's text box, so
   * keyboard users start there instead of Tabbing through the sidebar first. Does nothing if
   * the screen has no control that can take focus yet, or isn't in a window on screen.
   *
   * @param viewName the screen just shown
   */
  void focusFirstControl(String viewName) {
    Window window = SwingUtilities.getWindowAncestor(views);
    Container screen = cardNamed(viewName);
    if (window == null || !window.isShowing() || screen == null) {
      return;
    }
    Container content = screen instanceof ShellView shell ? shell.content() : screen;
    FocusTraversalPolicy policy = window.getFocusTraversalPolicy();
    Set<Component> seen = new HashSet<>();
    for (Component c = policy.getFirstComponent(window); c != null && seen.add(c);
        c = policy.getComponentAfter(window, c)) {
      if (SwingUtilities.isDescendingFrom(c, content)) {
        c.requestFocusInWindow();
        return;
      }
    }
  }

  private Container cardNamed(String viewName) {
    for (Component card : views.getComponents()) {
      if (viewName.equals(card.getName()) && card instanceof Container container) {
        return container;
      }
    }
    return null;
  }
}
