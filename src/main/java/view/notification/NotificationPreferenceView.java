
package view.notification;

import entity.Building;
import entity.FoodType;
import entity.Subject;
import interface_adapter.notification_preferences.NotificationPreferenceController;
import interface_adapter.notification_preferences.NotificationPreferenceViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeListener;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * View for configuring notification preferences.
 * Users can select preferred food types, related academic subjects,
 * campus buildings, and whether they only want events that do not
 * require registration.
 */
public class NotificationPreferenceView extends JPanel {

  private static final Color NAVY = new Color(22, 40, 78);
  private static final Color MUTED = new Color(99, 113, 135);

  private final NotificationPreferenceController controller;
  private final NotificationPreferenceViewModel viewModel;

  private final Set<JCheckBox> foodTypeCheckBoxes = new HashSet<>();
  private final Set<JCheckBox> subjectCheckBoxes = new HashSet<>();
  private final Set<JCheckBox> buildingCheckBoxes = new HashSet<>();

  private final JCheckBox noRegistrationCheckBox =
          new JCheckBox("Only show events that do not require registration");

  /**
   * Constructs the notification preference view.
   *
   * @param controller the controller for managing notification preferences
   * @param viewModel the view model containing the current preferences
   * @param buildings the available campus buildings
   */
  public NotificationPreferenceView(
          NotificationPreferenceController controller,
          NotificationPreferenceViewModel viewModel,
          List<Building> buildings) {

    this.controller = controller;
    this.viewModel = viewModel;

    setLayout(new BorderLayout(15, 15));
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

    JLabel title = new JLabel("Notification Preferences");
    title.setFont(new Font("SansSerif", Font.BOLD, 24));
    title.setForeground(NAVY);

    add(title, BorderLayout.NORTH);

    JPanel optionsPanel = new JPanel();
    optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
    optionsPanel.setBackground(Color.WHITE);

    optionsPanel.add(createFoodTypeSection());
    optionsPanel.add(Box.createVerticalStrut(20));

    optionsPanel.add(createSubjectSection());
    optionsPanel.add(Box.createVerticalStrut(20));

    optionsPanel.add(createBuildingSection(buildings));
    optionsPanel.add(Box.createVerticalStrut(20));

    optionsPanel.add(createRegistrationSection());

    JScrollPane scrollPane = new JScrollPane(optionsPanel);
    scrollPane.setBorder(null);
    scrollPane.getViewport().setBackground(Color.WHITE);

    add(scrollPane, BorderLayout.CENTER);
    add(createSaveButton(), BorderLayout.SOUTH);

    // Listen for preference updates from the ViewModel.
    viewModel.addPropertyChangeListener(
            event -> updatePreferencesFromViewModel()
    );

    loadPreferences();
  }

  /**
   * Creates the food type selection section.
   *
   * @return the food type selection panel
   */
  private JPanel createFoodTypeSection() {
    JPanel panel = createSectionPanel("Food Types");

    for (FoodType foodType : FoodType.values()) {
      JCheckBox checkBox = new JCheckBox(foodType.name());
      checkBox.setBackground(Color.WHITE);
      foodTypeCheckBoxes.add(checkBox);
      panel.add(checkBox);
    }

    return panel;
  }

  /**
   * Creates the academic subject selection section.
   *
   * @return the subject selection panel
   */
  private JPanel createSubjectSection() {
    JPanel panel = createSectionPanel("Subjects");

    for (Subject subject : Subject.values()) {
      JCheckBox checkBox = new JCheckBox(
              subject.name().replace("_", " "));
      checkBox.setBackground(Color.WHITE);
      checkBox.putClientProperty("subject", subject);
      subjectCheckBoxes.add(checkBox);
      panel.add(checkBox);
    }

    return panel;
  }

  /**
   * Creates the campus building selection section.
   *
   * @param buildings the available campus buildings
   * @return the building selection panel
   */
  private JPanel createBuildingSection(List<Building> buildings) {
    JPanel panel = createSectionPanel("Buildings");

    buildings.stream()
            .map(Building::getBuildingName)
            .distinct()
            .sorted()
            .forEach(name -> {
              JCheckBox checkBox = new JCheckBox(name);
              checkBox.setBackground(Color.WHITE);
              buildingCheckBoxes.add(checkBox);
              panel.add(checkBox);
            });

    return panel;
  }

  /**
   * Creates the registration preference section.
   *
   * @return the registration preference panel
   */
  private JPanel createRegistrationSection() {
    JPanel panel = createSectionPanel("Registration");

    noRegistrationCheckBox.setBackground(Color.WHITE);
    panel.add(noRegistrationCheckBox);

    return panel;
  }

  /**
   * Creates a titled panel for a preference category.
   *
   * @param title the section title
   * @return the section panel
   */
  private JPanel createSectionPanel(String title) {
    JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(220, 228, 240)),
            title));

    return panel;
  }

  /**
   * Creates the button used to save notification preferences.
   *
   * @return the save button panel
   */
  private JPanel createSaveButton() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(Color.WHITE);

    JButton saveButton = new JButton("Save Preferences");
    saveButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    saveButton.addActionListener(event -> savePreferences());

    panel.add(saveButton, BorderLayout.EAST);

    return panel;
  }

  /**
   * Saves the selected options as the user's notification preferences.
   * The selected values are passed to the controller, which handles
   * the use case execution.
   */
  private void savePreferences() {
    Set<FoodType> selectedFoodTypes = new HashSet<>();

    for (JCheckBox checkBox : foodTypeCheckBoxes) {
      if (checkBox.isSelected()) {
        selectedFoodTypes.add(
                FoodType.valueOf(checkBox.getText()));
      }
    }

    Set<Subject> selectedSubjects = new HashSet<>();

    for (JCheckBox checkBox : subjectCheckBoxes) {
      if (checkBox.isSelected()) {
        selectedSubjects.add(
                (Subject) checkBox.getClientProperty("subject"));
      }
    }

    Set<String> selectedBuildings = new HashSet<>();

    for (JCheckBox checkBox : buildingCheckBoxes) {
      if (checkBox.isSelected()) {
        selectedBuildings.add(checkBox.getText());
      }
    }

    controller.savePreferences(
            selectedFoodTypes,
            selectedSubjects,
            selectedBuildings,
            noRegistrationCheckBox.isSelected()
    );

    JOptionPane.showMessageDialog(
            this,
            "Your notification preferences have been saved.",
            "Preferences Saved",
            JOptionPane.INFORMATION_MESSAGE);
  }

  /**
   * Requests the previously saved preferences through the controller.
   * The presenter will update the ViewModel with the retrieved data.
   */
  private void loadPreferences() {
    controller.getPreferences();
  }

  /**
   * Updates the preference checkboxes using the data stored in the ViewModel.
   */
  private void updatePreferencesFromViewModel() {
    Set<FoodType> selectedFoodTypes = viewModel.getFoodTypes();
    Set<Subject> selectedSubjects = viewModel.getRelatedSubjects();
    Set<String> selectedBuildings = viewModel.getBuildingNames();

    for (JCheckBox checkBox : foodTypeCheckBoxes) {
      checkBox.setSelected(
              selectedFoodTypes.contains(
                      FoodType.valueOf(checkBox.getText()))
      );
    }

    for (JCheckBox checkBox : subjectCheckBoxes) {
      Subject subject =
              (Subject) checkBox.getClientProperty("subject");

      checkBox.setSelected(selectedSubjects.contains(subject));
    }

    for (JCheckBox checkBox : buildingCheckBoxes) {
      checkBox.setSelected(
              selectedBuildings.contains(checkBox.getText())
      );
    }

    noRegistrationCheckBox.setSelected(
            viewModel.isNoRegistrationOnly()
    );
  }
}
