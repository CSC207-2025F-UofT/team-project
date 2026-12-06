package view;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import interfaceadapter.LoggedInViewModel;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.navigation.NavigationController;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.TimeUnit;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class ViewManagerTest {

  @Test
  void navigateTo_otherCard_showsOnlyThatCard() {
    CardLayout cardLayout = new CardLayout();
    JPanel views = new JPanel(cardLayout);
    JPanel first = new JPanel();
    JPanel second = new JPanel();
    views.add(first, "first");
    views.add(second, "second");
    ViewManagerModel model = new ViewManagerModel();
    new ViewManager(views, cardLayout, model);

    new NavigationController(model).navigateTo("second");

    assertTrue(second.isVisible());
    assertFalse(first.isVisible());
  }

  @Test
  void navigateTo_screenInWindow_focusesItsFirstControlNotTheSidebar() throws Exception {
    // Needs a real window, so it doesn't run on a build server without a screen
    assumeFalse(GraphicsEnvironment.isHeadless());

    // Inputs: a screen with the sidebar and a text box, in a window off the screen
    CardLayout cardLayout = new CardLayout();
    JPanel views = new JPanel(cardLayout);
    ViewManagerModel model = new ViewManagerModel();
    NavigationController navigation = new NavigationController(model);
    JPanel content = new JPanel();
    JTextField box = new JTextField(10);
    content.add(box);
    views.add(new JPanel(), "first");
    views.add(new ShellView("search", SidebarItem.SEARCH, navigation, new LoggedInViewModel(),
        () -> { }, () -> { }, content), "search");
    new ViewManager(views, cardLayout, model);
    JFrame frame = new JFrame();
    SwingUtilities.invokeAndWait(() -> {
      frame.add(views);
      frame.pack();
      frame.setLocation(-20_000, -20_000);
      frame.setVisible(true);
    });

    // Action
    SwingUtilities.invokeAndWait(() -> navigation.navigateTo("search"));

    // Assertion: the text box, not the sidebar's first button
    Component focused = waitForFocusOwner(frame, box);
    SwingUtilities.invokeAndWait(frame::dispose);
    assertSame(box, focused);
  }

  /** Waits up to 5 seconds for {@code expected} to become the window's focus owner. */
  private static Component waitForFocusOwner(JFrame frame, Component expected)
      throws Exception {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
    Component[] owner = new Component[1];
    do {
      SwingUtilities.invokeAndWait(() -> owner[0] = frame.getMostRecentFocusOwner());
      if (owner[0] == expected) {
        return owner[0];
      }
      Thread.sleep(20);
    } while (System.nanoTime() < deadline);
    return owner[0];
  }
}
