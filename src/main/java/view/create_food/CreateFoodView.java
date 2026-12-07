package view.create_food;

import entity.Building;
import entity.FoodType;
import entity.Location;
import entity.Subject;
import interface_adapter.create_food.CreateFoodController;
import interface_adapter.create_food.CreateFoodViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;


/**
 * View for creating a food event.
 */
public class CreateFoodView extends JPanel {

  private static final Color BACKGROUND =
          new Color(245, 248, 253);
  private static final Color NAVY =
          new Color(22, 40, 78);
  private static final Color BLUE =
          new Color(45, 120, 235);

  private final CreateFoodController controller;
  private final CreateFoodViewModel viewModel;
  private final JTextField titleField = new JTextField();
  private final JTextArea descriptionArea = new JTextArea(4, 20);
  private final JTextField roomField = new JTextField();
  private final JTextField expirationField = new JTextField();
  private final JComboBox<FoodType> foodTypeBox = new JComboBox<>(FoodType.values());
  private final JComboBox<Subject> subjectBox = new JComboBox<>(Subject.values());
  private final JCheckBox registrationBox = new JCheckBox("Registration required");
  private final JButton createButton = new JButton("Create Food Event");

  private final JComboBox<Building> buildingBox = new JComboBox<>();

  /**
   * Constructs the Create Food Event view.
   */
  public CreateFoodView(
          List<Building> buildings,
          CreateFoodController controller,
          CreateFoodViewModel viewModel) {

    this.controller = controller;
    this.viewModel = viewModel;
    for (Building building : buildings) {
      buildingBox.addItem(building);
    }

    buildingBox.setRenderer(new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(
              JList<?> list,
              Object value,
              int index,
              boolean isSelected,
              boolean cellHasFocus) {

        super.getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus);

        if (value instanceof Building) {
          Building building = (Building) value;
          setText(building.getBuildingName());
        }

        return this;
      }
    });

    setLayout(new BorderLayout(0, 20));
    setBackground(BACKGROUND);
    setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

    JLabel heading = new JLabel("Create Food Event");
    heading.setFont(new Font("SansSerif", Font.BOLD, 27));
    heading.setForeground(NAVY);
    heading.setHorizontalAlignment(JLabel.CENTER);
    add(heading, BorderLayout.NORTH);

    descriptionArea.setLineWrap(true);
    descriptionArea.setWrapStyleWord(true);
    descriptionArea.setBorder(
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
    );
    registrationBox.setBackground(Color.WHITE);

    // Create the form.
    JPanel form = new JPanel();
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
    form.setBackground(Color.WHITE);
    form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(215, 222, 232)),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
    ));

    addFormRow(form, "Title:", titleField, 38);
    addFormRow(form, "Description:",
            new JScrollPane(descriptionArea), 95);
    addFormRow(form, "Building:", buildingBox, 38);
    addFormRow(form, "Room Number:", roomField, 38);
    addFormRow(form, "Food Type:", foodTypeBox, 38);
    addFormRow(form, "Related Subject:", subjectBox, 38);
    addFormRow(form, "Expiration (Optional):",
        expirationField, 38);

    expirationField.setToolTipText(
        "Format: MM-dd HH:mm. Leave blank for 2 hours.");
    addFormRow(form, "Registration:", registrationBox, 38);

    add(form, BorderLayout.CENTER);
    createButton.setBackground(BLUE);
    createButton.setForeground(Color.WHITE);
    createButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    createButton.setFocusPainted(false);
    createButton.setBorderPainted(false);
    createButton.setOpaque(true);
    createButton.setPreferredSize(new Dimension(180, 40));
    add(createButton, BorderLayout.SOUTH);

    createButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent event) {
        createFoodEvent();
      }
    });
  }

  private LocalDateTime getExpirationTime() {
    String text = expirationField.getText().trim();

    if (text.isEmpty()) {
      return null;
    }

    int year = LocalDateTime.now().getYear();

    DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(
                java.time.format.ResolverStyle.STRICT);

    String input = year + "-" + text;

    return LocalDateTime.parse(input, formatter);
  }

  private void createFoodEvent() {
    try {
      LocalDateTime expiresAt = getExpirationTime();

      Building building = (Building) buildingBox.getSelectedItem();

      if (building == null) {
        JOptionPane.showMessageDialog(
                    this,
                    "Please select a building.",
                    "Missing Building",
                    JOptionPane.ERROR_MESSAGE
        );
        return;
      }

      Location location = new Location(
                    building,
                    roomField.getText().trim()
      );

      FoodType selectedFoodType =
                (FoodType) foodTypeBox.getSelectedItem();

      Subject selectedSubject =
                (Subject) subjectBox.getSelectedItem();

      if (selectedFoodType == null || selectedSubject == null) {
        JOptionPane.showMessageDialog(
                    this,
                    "Please select a food type and a subject.",
                    "Missing Selection",
                    JOptionPane.ERROR_MESSAGE
        );
        return;
      }

      controller.execute(
                    titleField.getText().trim(),
                    descriptionArea.getText().trim(),
                    location,
                    Set.of(selectedFoodType),
                    Set.of(selectedSubject),
                    registrationBox.isSelected(),
                    expiresAt
      );

      JOptionPane.showMessageDialog(
                    this,
                    viewModel.getMessage()
      );
      if (viewModel.isSuccess()) {
        clearForm();
      }

    } catch (DateTimeParseException exception) {
      JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid expiration time.\n"
                            + "Format: MM-dd HH:mm",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE
      );
    }
  }

  /**
   * Clears all input information after successfully creating a food event.
   */
  private void clearForm() {
    titleField.setText("");
    descriptionArea.setText("");
    roomField.setText("");
    expirationField.setText("");

    buildingBox.setSelectedIndex(0);
    foodTypeBox.setSelectedIndex(0);
    subjectBox.setSelectedIndex(0);

    registrationBox.setSelected(false);
  }

  /**
   * Adds a labeled input row to the form.
   *
   * @param form the form panel
   * @param labelText the label text
   * @param input the input component
   * @param height the row height
   */
  private void addFormRow(
          JPanel form,
          String labelText,
          JComponent input,
          int height) {

    JPanel row = new JPanel(new BorderLayout(15, 0));
    row.setBackground(Color.WHITE);

    JLabel label = new JLabel(labelText);
    label.setFont(new Font("SansSerif", Font.PLAIN, 14));
    label.setForeground(NAVY);
    label.setPreferredSize(new Dimension(190, height));

    input.setFont(new Font("SansSerif", Font.PLAIN, 14));
    input.setPreferredSize(new Dimension(300, height));

    row.add(label, BorderLayout.WEST);
    row.add(input, BorderLayout.CENTER);

    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    row.setAlignmentX(LEFT_ALIGNMENT);

    form.add(row);
    form.add(Box.createVerticalStrut(12));
  }
}
