
package view.notification;

import interface_adapter.manage_notification.NotificationDisplayData;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

/**
 * Custom cell renderer for displaying notifications in a JList.
 *
 * <p>Each notification displays its read status, associated food event
 * title, food types, building name, and creation time.</p>
 */
public class NotificationCellRenderer
        extends JPanel implements ListCellRenderer<NotificationDisplayData> {

  private static final Color SELECTED_BACKGROUND =
          new Color(229, 239, 255);

  private static final Color NORMAL_BACKGROUND = Color.WHITE;

  private static final Color BLUE = new Color(45, 120, 235);

  private static final Color MUTED = new Color(99, 113, 135);

  private final JLabel statusLabel = new JLabel();
  private final JLabel titleLabel = new JLabel();
  private final JLabel informationLabel = new JLabel();
  private final JLabel timeLabel = new JLabel();

  /**
   * Constructs the notification cell renderer.
   * Initializes the labels and layout used to display each notification.
   */
  public NotificationCellRenderer() {
    setLayout(new BorderLayout(8, 6));
    setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

    JPanel headingPanel = new JPanel(new BorderLayout(8, 0));
    headingPanel.setOpaque(false);

    statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
    titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));

    informationLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
    informationLabel.setForeground(MUTED);

    timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
    timeLabel.setForeground(MUTED);

    headingPanel.add(statusLabel, BorderLayout.WEST);
    headingPanel.add(titleLabel, BorderLayout.CENTER);

    JPanel contentPanel = new JPanel(new BorderLayout(0, 5));
    contentPanel.setOpaque(false);
    contentPanel.add(headingPanel, BorderLayout.NORTH);
    contentPanel.add(informationLabel, BorderLayout.CENTER);
    contentPanel.add(timeLabel, BorderLayout.SOUTH);

    add(contentPanel, BorderLayout.CENTER);
  }

  /**
   * Configures the component used to display a notification.
   *
   * @param list the list containing the notification
   * @param notification the notification display data
   * @param index the index of the notification
   * @param isSelected whether the notification is selected
   * @param cellHasFocus whether the notification cell has focus
   * @return the component used to render the notification
   */
  @Override
  public Component getListCellRendererComponent(
          JList<? extends NotificationDisplayData> list,
          NotificationDisplayData notification,
          int index,
          boolean isSelected,
          boolean cellHasFocus) {

    if (notification.isRead()) {
      statusLabel.setText("Read");
      statusLabel.setForeground(MUTED);
    } else {
      statusLabel.setText("Unread");
      statusLabel.setForeground(BLUE);
    }

    titleLabel.setText(notification.getTitle());

    informationLabel.setText(
            notification.getFoodTypes()
                    + " · "
                    + notification.getLocation().split(", Room")[0]
    );

    timeLabel.setText(notification.getCreatedAt());

    setBackground(isSelected
            ? SELECTED_BACKGROUND
            : NORMAL_BACKGROUND);

    setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                    isSelected
                            ? SELECTED_BACKGROUND
                            : new Color(235, 238, 243)),
            BorderFactory.createEmptyBorder(11, 13, 11, 13)));

    return this;
  }
}
