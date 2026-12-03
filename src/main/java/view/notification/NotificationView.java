
package view.notification;

import entity.Building;
import interface_adapter.manage_notification.ManageNotificationController;
import interface_adapter.manage_notification.ManageNotificationViewModel;
import interface_adapter.manage_notification.NotificationDisplayData;
import interface_adapter.notification_preferences.NotificationPreferenceController;
import interface_adapter.notification_preferences.NotificationPreferenceViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;

/**
 * Main view for managing notifications and notification preferences.
 *
 * <p>The view contains two tabs: My Notifications and Preferences.
 * The notifications tab displays a list of notifications and the
 * details of the selected food event. Users can mark notifications
 * as read or delete them.</p>
 */
public class NotificationView extends JPanel {

  private static final Color BACKGROUND = new Color(245, 248, 253);
  private static final Color NAVY = new Color(22, 40, 78);
  private static final Color MUTED = new Color(99, 113, 135);

  private final ManageNotificationController manageController;
  private final ManageNotificationViewModel viewModel;

  private final DefaultListModel<NotificationDisplayData> notificationListModel =
          new DefaultListModel<>();

  private final JList<NotificationDisplayData> notificationList =
          new JList<>(notificationListModel);

  private final JPanel detailsPanel = new JPanel();

  private final JLabel titleLabel = new JLabel();
  private final JLabel descriptionLabel = new JLabel();
  private final JLabel locationLabel = new JLabel();
  private final JLabel foodTypeLabel = new JLabel();
  private final JLabel subjectLabel = new JLabel();
  private final JLabel registrationLabel = new JLabel();
  private final JLabel createdAtLabel = new JLabel();

  private final JButton markAsReadButton =
          new JButton("Mark as Read");

  private final JButton deleteButton =
          new JButton("Delete");

  /**
   * Constructs the notification view.
   *
   * @param manageController the controller for managing notifications
   * @param viewModel the view model containing notification display data
   * @param preferenceController the controller for managing preferences
   * @param preferenceViewModel the view model containing notification preferences
   * @param buildings the available campus buildings
   */
  public NotificationView(
          ManageNotificationController manageController,
          ManageNotificationViewModel viewModel,
          NotificationPreferenceController preferenceController,
          NotificationPreferenceViewModel preferenceViewModel,
          List<Building> buildings) {

    this.manageController = manageController;
    this.viewModel = viewModel;

    setLayout(new BorderLayout());
    setBackground(BACKGROUND);

    JTabbedPane tabbedPane = new JTabbedPane();

    tabbedPane.addTab(
            "My Notifications",
            createNotificationsPanel());

    tabbedPane.addTab(
            "Preferences",
            new NotificationPreferenceView(
                    preferenceController,
                    preferenceViewModel,
                    buildings));

    tabbedPane.addChangeListener(event -> {
      if (tabbedPane.getSelectedIndex() == 0) {
        refreshNotifications();
      }
    });

    add(tabbedPane, BorderLayout.CENTER);

    // Listen for changes in the notification view model.
    viewModel.addPropertyChangeListener(
            event -> updateNotificationList());

    refreshNotifications();
  }

  /**
   * Creates the My Notifications tab.
   *
   * @return the notifications panel
   */
  private JPanel createNotificationsPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(BACKGROUND);
    panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    JLabel heading = new JLabel("Notification List");
    heading.setFont(new Font("SansSerif", Font.BOLD, 21));
    heading.setForeground(NAVY);

    JPanel listPanel = new JPanel(new BorderLayout(0, 12));
    listPanel.setBackground(Color.WHITE);
    listPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 228, 240)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)));

    listPanel.add(heading, BorderLayout.NORTH);

    notificationList.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION);

    notificationList.setCellRenderer(
            new NotificationCellRenderer());

    notificationList.setFixedCellHeight(100);
    notificationList.setBackground(Color.WHITE);

    notificationList.addListSelectionListener(event -> {
      if (!event.getValueIsAdjusting()) {
        showNotificationDetails(
                notificationList.getSelectedValue());
      }
    });

    JScrollPane listScrollPane =
            new JScrollPane(notificationList);

    listScrollPane.setBorder(null);
    listPanel.add(listScrollPane, BorderLayout.CENTER);

    JPanel rightPanel = createDetailsPanel();

    JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            listPanel,
            rightPanel);

    splitPane.setResizeWeight(0.48);
    splitPane.setDividerLocation(0.48);
    splitPane.setBorder(null);
    splitPane.setBackground(BACKGROUND);

    panel.add(splitPane, BorderLayout.CENTER);

    return panel;
  }

  /**
   * Creates the panel that displays the selected food event details.
   *
   * @return the details panel
   */
  private JPanel createDetailsPanel() {
    detailsPanel.setLayout(new BorderLayout(0, 15));
    detailsPanel.setBackground(Color.WHITE);
    detailsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 228, 240)),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)));

    titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
    titleLabel.setForeground(NAVY);

    JPanel informationPanel = new JPanel(new GridLayout(0, 1, 0, 12));
    informationPanel.setBackground(Color.WHITE);

    informationPanel.add(createInformationSection(
            "Description", descriptionLabel));

    informationPanel.add(createInformationSection(
            "Location", locationLabel));

    informationPanel.add(createInformationSection(
            "Food Type", foodTypeLabel));

    informationPanel.add(createInformationSection(
            "Related Subjects", subjectLabel));

    informationPanel.add(createInformationSection(
            "Registration", registrationLabel));

    informationPanel.add(createInformationSection(
            "Notification Time", createdAtLabel));

    JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
    contentPanel.setBackground(Color.WHITE);
    contentPanel.add(titleLabel, BorderLayout.NORTH);
    contentPanel.add(informationPanel, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 10));
    buttonPanel.setBackground(Color.WHITE);

    markAsReadButton.addActionListener(
            event -> markSelectedAsRead());

    deleteButton.addActionListener(
            event -> deleteSelectedNotification());

    buttonPanel.add(markAsReadButton);
    buttonPanel.add(deleteButton);

    detailsPanel.add(contentPanel, BorderLayout.CENTER);
    detailsPanel.add(buttonPanel, BorderLayout.SOUTH);

    showNotificationDetails(null);

    return detailsPanel;
  }

  /**
   * Creates a labeled section for displaying food event information.
   *
   * @param title the section heading
   * @param valueLabel the label containing the section value
   * @return the information section panel
   */
  private JPanel createInformationSection(
          String title,
          JLabel valueLabel) {

    JPanel panel = new JPanel(new BorderLayout(0, 5));
    panel.setBackground(Color.WHITE);

    JLabel heading = new JLabel(title);
    heading.setFont(new Font("SansSerif", Font.BOLD, 15));
    heading.setForeground(NAVY);

    valueLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    valueLabel.setForeground(MUTED);

    panel.add(heading, BorderLayout.NORTH);
    panel.add(valueLabel, BorderLayout.CENTER);

    return panel;
  }

  /**
   * Displays the details of the selected notification.
   *
   * @param notification the selected notification display data,
   *                     or null if none is selected
   */
  private void showNotificationDetails(
          NotificationDisplayData notification) {

    if (notification == null) {
      titleLabel.setText("Select a notification");
      descriptionLabel.setText("");
      locationLabel.setText("");
      foodTypeLabel.setText("");
      subjectLabel.setText("");
      registrationLabel.setText("");
      createdAtLabel.setText("");

      markAsReadButton.setEnabled(false);
      deleteButton.setEnabled(false);
      return;
    }

    titleLabel.setText(notification.getTitle());
    descriptionLabel.setText(notification.getDescription());
    locationLabel.setText(notification.getLocation());
    foodTypeLabel.setText(notification.getFoodTypes());
    subjectLabel.setText(notification.getRelatedSubjects());
    registrationLabel.setText(notification.getRegistration());
    createdAtLabel.setText(notification.getCreatedAt());

    markAsReadButton.setEnabled(!notification.isRead());
    deleteButton.setEnabled(true);
  }

  /**
   * Marks the currently selected notification as read.
   *
   * <p>The request is sent through the controller.
   * The presenter subsequently updates the view model.</p>
   */
  private void markSelectedAsRead() {
    NotificationDisplayData selected =
            notificationList.getSelectedValue();

    if (selected == null) {
      return;
    }

    manageController.markAsRead(
            selected.getNotificationId());
  }

  /**
   * Deletes the currently selected notification.
   *
   * <p>The request is sent through the controller after
   * the user confirms the deletion.</p>
   */
  private void deleteSelectedNotification() {
    NotificationDisplayData selected =
            notificationList.getSelectedValue();

    if (selected == null) {
      return;
    }

    int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this notification?",
            "Delete Notification",
            JOptionPane.YES_NO_OPTION);

    if (result != JOptionPane.YES_OPTION) {
      return;
    }

    manageController.deleteNotification(
            selected.getNotificationId());
  }

  /**
   * Requests the latest notifications through the controller.
   */
  public void refreshNotifications() {
    manageController.getNotifications();
  }

  /**
   * Updates the notification list using the latest view model data.
   *
   * <p>The first notification is selected automatically when the list
   * is not empty. If no notifications exist, the details panel
   * displays its empty selection state.</p>
   */
  private void updateNotificationList() {
    notificationListModel.clear();

    List<NotificationDisplayData> notifications =
            viewModel.getNotifications();

    for (NotificationDisplayData notification : notifications) {
      notificationListModel.addElement(notification);
    }

    if (!notificationListModel.isEmpty()) {
      notificationList.setSelectedIndex(0);
    } else {
      notificationList.clearSelection();
      showNotificationDetails(null);
    }

    notificationList.repaint();
  }
}
