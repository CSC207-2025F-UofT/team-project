package view;

import interface_adapter.ViewNames;
import interface_adapter.profile.ProfileController;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;


/**
 * Displays user profile information and allows profile updates.
 */
public class ProfileView extends JPanel implements PropertyChangeListener {
  private final ProfileViewModel profileViewModel;
  private ProfileController profileController;

  private final JTextField nameField = new JTextField(20);
  private final JTextField usernameField = new JTextField(20);
  private final JTextField zipCodeField = new JTextField(20);
  private final JTextField countryCodeField = new JTextField(20);

  private final JButton saveButton = new JButton("Save Changes");
  private final JButton backButton = new JButton("Back");
  private final JButton logoutButton = new JButton("Log Out");
  private final JLabel messageLabel = new JLabel("");

  private final Color darkest = Color.decode("#d45776");
  private final Color lightest = Color.decode("#fffcfd");

  /**
   * Constructs the profile view.
   *
   * @param profileViewModel the view model containing the profile state
   */
  public ProfileView(
          ProfileViewModel profileViewModel) {
    this.profileViewModel = profileViewModel;
    this.profileViewModel.addPropertyChangeListener(this);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    JLabel title = new JLabel("My Profile");
    title.setFont(new Font("SansSerif", Font.BOLD, 28));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    title.setFont(new Font("Apple Chancery", Font.BOLD, 30));
    title.setForeground(darkest);

    saveButton.setForeground(darkest);
    backButton.setForeground(darkest);
    logoutButton.setForeground(darkest);

    add(Box.createVerticalStrut(50));
    add(title);
    add(Box.createVerticalStrut(20));

    usernameField.setEditable(false);

    saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);


    JPanel main = new JPanel();
    main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
    main.add(Box.createVerticalStrut(20));
    main.add(createField("Name", nameField));
    main.add(Box.createVerticalStrut(5));
    main.add(createField("Username", usernameField));
    main.add(Box.createVerticalStrut(5));
    main.add(createField("Zip / Postal Code", zipCodeField));
    main.add(Box.createVerticalStrut(5));
    main.add(createField("Country Code", countryCodeField));
    main.add(Box.createVerticalStrut(10));
    main.add(saveButton);
    main.add(Box.createVerticalStrut(5));
    main.add(messageLabel);
    main.add(Box.createVerticalStrut(30));
    main.setBackground(lightest);
    main.setMaximumSize(new java.awt.Dimension(
        425, main.getPreferredSize().height));
    main.setBorder(BorderFactory.createLineBorder(darkest, 3, true));
    add(main);

    JPanel directory = new JPanel();
    directory.setLayout(new BoxLayout(directory, BoxLayout.X_AXIS));
    directory.add(Box.createVerticalStrut(15));
    directory.add(backButton);
    directory.add(logoutButton);
    directory.add(Box.createVerticalStrut(15));
    directory.setOpaque(false);
    directory.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
    directory.setMaximumSize(new java.awt.Dimension(
        Integer.MAX_VALUE, directory.getPreferredSize().height));
    add(directory);

    saveButton.addActionListener(e -> submit());
    logoutButton.addActionListener(e -> profileController.logout());
  }

  private JPanel createField(String label, JTextField field) {
    JPanel panel = new JPanel(new FlowLayout());
    JLabel fieldLabel = new JLabel(label);
    fieldLabel.setPreferredSize(new Dimension(140, 25));

    panel.add(fieldLabel);
    panel.add(field);

    fieldLabel.setForeground(darkest);
    panel.setMaximumSize(new Dimension(420, 45));
    panel.setBackground(lightest);
    panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));

    return panel;
  }

  private void submit() {

    profileController.execute(
        nameField.getText(),
        zipCodeField.getText(),
        countryCodeField.getText()
    );
  }

  public void setProfileController(ProfileController controller) {
    this.profileController = controller;
  }

  public void setBackAction(Runnable action) {
    backButton.addActionListener(e -> action.run());
  }

  public String getViewName() {
    return ViewNames.PROFILE;
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    ProfileState state = profileViewModel.getState();

    if (state.isSuccess() || state.getMessage().isEmpty()) {
      usernameField.setText(state.getUsername());
      nameField.setText(state.getName());
      zipCodeField.setText(state.getZipCode());
      countryCodeField.setText(state.getCountryCode());
    }

    if (state.isSuccess()) {
      messageLabel.setForeground(new Color(0, 128, 0));
    } else {
      messageLabel.setForeground(Color.RED);
    }

    messageLabel.setText(state.getMessage());
  }

  private final Image background = new ImageIcon(
      Objects.requireNonNull(getClass().getResource("/background.JPEG"))
  ).getImage();

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
  }

}
