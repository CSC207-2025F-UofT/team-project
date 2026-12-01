package view;

import interfaceadapter.navigation.NavigationController;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Content for a screen that has not been built yet: its title, then an empty card saying which
 * user story builds it, which wireframe to follow, and buttons for the moves the navigation map
 * allows from it.
 *
 * <p>The feature owner replaces this with their real view by changing only their own {@code
 * addXView()} method in {@code AppBuilder}.
 */
public class PlaceholderView extends JPanel {

  /**
   * Builds the placeholder.
   *
   * @param title the page title
   * @param userStories which user stories the real screen covers, e.g. {@code "US-03"}
   * @param wireframe the wireframe file to follow, e.g. {@code "03-search.svg"}
   * @param navigation used to switch screens when a link is clicked
   * @param links the screens reachable from this one
   */
  public PlaceholderView(
      String title,
      String userStories,
      String wireframe,
      NavigationController navigation,
      List<NavLink> links) {
    super(new BorderLayout(0, 28));
    setBackground(Theme.BACKGROUND);
    setBorder(BorderFactory.createEmptyBorder(48, 40, 40, 40));

    add(Theme.h1(title), BorderLayout.NORTH);
    add(emptyCard(userStories, wireframe, navigation, links), BorderLayout.CENTER);
  }

  private static JComponent emptyCard(
      String userStories, String wireframe, NavigationController navigation, List<NavLink> links) {
    JPanel message = new JPanel();
    message.setLayout(new BoxLayout(message, BoxLayout.Y_AXIS));
    message.setOpaque(false);
    message.add(centered(Theme.h2("Coming in " + userStories)));
    message.add(Box.createVerticalStrut(8));
    message.add(centered(Theme.small("Design: docs/wireframes/" + wireframe)));

    if (!links.isEmpty()) {
      JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
      buttons.setOpaque(false);
      for (NavLink link : links) {
        JButton button =
            link.primary()
                ? Theme.primaryButton(link.label())
                : Theme.secondaryButton(link.label());
        button.addActionListener(e -> navigation.navigateTo(link.target()));
        buttons.add(button);
      }
      message.add(Box.createVerticalStrut(28));
      message.add(centered(buttons));
    }

    RoundedPanel card = new RoundedPanel(new GridBagLayout(), Theme.SURFACE, 16);
    card.add(message);
    return card;
  }

  private static JComponent centered(JComponent component) {
    component.setAlignmentX(Component.CENTER_ALIGNMENT);
    component.setMaximumSize(component.getPreferredSize());
    return component;
  }
}
