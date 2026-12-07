package view.browse_food;

import interface_adapter.browse_food.FoodEventDisplayData;

import javax.swing.*;
import java.awt.*;

/**
 * Renders food events as rounded cards.
 */
public class FoodEventCardRenderer
    implements ListCellRenderer<FoodEventDisplayData> {

  private static final Color NAVY = new Color(22, 40, 78);
  private static final Color MUTED = new Color(99, 113, 135);
  private static final Color BLUE = new Color(45, 120, 235);

  @Override
  public Component getListCellRendererComponent(
      JList<? extends FoodEventDisplayData> list,
      FoodEventDisplayData value,
      int index,
      boolean isSelected,
      boolean cellHasFocus) {

    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.setOpaque(false);
    wrapper.setBorder(
        BorderFactory.createEmptyBorder(5, 10, 5, 10));

    RoundedPanel card = new RoundedPanel(isSelected);
    card.setLayout(new BorderLayout(12, 0));
    card.setBorder(
        BorderFactory.createEmptyBorder(12, 15, 12, 15));

    JPanel information = new JPanel();
    information.setOpaque(false);
    information.setLayout(
        new BoxLayout(information, BoxLayout.Y_AXIS));

    JLabel titleLabel = new JLabel(value.getTitle());
    titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
    titleLabel.setForeground(NAVY);

    information.add(titleLabel);
    information.add(Box.createVerticalStrut(6));

    JLabel locationLabel = new JLabel(
        "⌖  " + value.getBuildingName());

    locationLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
    locationLabel.setForeground(MUTED);

    information.add(locationLabel);
    information.add(Box.createVerticalStrut(8));

    JLabel tagsLabel = new JLabel(
        value.getFoodTypes() + "    •    "
            + value.getRegistrationText());

    tagsLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
    tagsLabel.setForeground(BLUE);

    information.add(tagsLabel);
    card.add(information, BorderLayout.CENTER);

    JLabel arrow = new JLabel("›");
    arrow.setFont(new Font("SansSerif", Font.PLAIN, 26));
    arrow.setForeground(MUTED);

    card.add(arrow, BorderLayout.EAST);
    wrapper.add(card, BorderLayout.CENTER);

    return wrapper;
  }

  /**
   * Rounded background and border for an event card.
   */
  private static class RoundedPanel extends JPanel {
    private final boolean selected;

    RoundedPanel(boolean selected) {
      this.selected = selected;
      setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
      super.paintComponent(graphics);

      Graphics2D g2 = (Graphics2D) graphics.create();

      g2.setRenderingHint(
          RenderingHints.KEY_ANTIALIASING,
          RenderingHints.VALUE_ANTIALIAS_ON);

      if (selected) {
        g2.setColor(new Color(232, 242, 255));
      } else {
        g2.setColor(Color.WHITE);
      }

      g2.fillRoundRect(
          1, 1, getWidth() - 3, getHeight() - 3, 16, 16);

      g2.setColor(selected
          ? BLUE : new Color(215, 222, 232));

      g2.drawRoundRect(
          1, 1, getWidth() - 3, getHeight() - 3, 16, 16);

      g2.dispose();
    }
  }
}