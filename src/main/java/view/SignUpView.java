package view;

import interface_adapter.SignUp.SignUpController;
import interface_adapter.SignUp.SignUpState;
import interface_adapter.SignUp.SignUpViewModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Displays the registration interface and collects new user information.
 */
public class SignUpView extends JPanel implements PropertyChangeListener {
  private final SignUpViewModel signUpViewModel;
  private SignUpController signUpController;

  private final JTextField nameField = new JTextField(20);
  private final JTextField usernameField = new JTextField(20);
  private final JPasswordField passwordField = new JPasswordField(20);
  private final JPasswordField confirmPasswordField = new JPasswordField(20);
  private final JTextField zipCodeField = new JTextField(20);
  private final JTextField countryCodeField = new JTextField(20);

  private final JButton signUpButton = new JButton("Sign Up");
  private final JLabel messageLabel = new JLabel("");
  private final JButton loginButton = new JButton("Log In");

  private final Color darkest = Color.decode("#d45776");
  private final Color lightest = Color.decode("#fffcfd");

  /**
   * Constructs the sign up view.
   *
   * @param signUpViewModel the view model containing the registration state
   */
  public SignUpView(
          SignUpViewModel signUpViewModel) {
    this.signUpViewModel = signUpViewModel;
    this.signUpViewModel.addPropertyChangeListener(this);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    signUpButton.setForeground(darkest);

    JLabel title = new JLabel("Create Account");
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    title.setFont(new Font("Apple Chancery", Font.BOLD, 30));
    title.setForeground(darkest);

    add(Box.createVerticalStrut(35));
    add(title);
    add(Box.createVerticalStrut(20));

    signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

    JPanel main = new JPanel();
    main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
    main.add(Box.createVerticalStrut(20));
    main.add(createField("Name", nameField));
    main.add(Box.createVerticalStrut(5));
    main.add(createField("Username", usernameField));
    main.add(Box.createVerticalStrut(5));
    main.add(createField("Password", passwordField));
    main.add(Box.createVerticalStrut(5));
    main.add(createField("Confirm Password", confirmPasswordField));
    main.add(Box.createVerticalStrut(5));
    main.add(createField("Zip / Postal Code", zipCodeField));
    main.add(Box.createVerticalStrut(5));
    main.add(createField("Country Code", countryCodeField));
    main.add(Box.createVerticalStrut(10));
    main.add(signUpButton);
    main.add(messageLabel);
    main.add(Box.createVerticalStrut(30));
    main.setBackground(lightest);
    main.setMaximumSize(new java.awt.Dimension(
        425, main.getPreferredSize().height));
    main.setBorder(BorderFactory.createLineBorder(darkest, 3, true));
    add(main);

    JLabel loginLabel = new JLabel("Already have an account?");
    loginLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    loginLabel.setForeground(Color.decode("#9c4359"));
    loginButton.setForeground(darkest);

    JPanel logInPanel = new JPanel();
    logInPanel.setLayout(new BoxLayout(logInPanel, BoxLayout.X_AXIS));
    logInPanel.add(Box.createVerticalStrut(15));
    logInPanel.add(loginLabel);
    logInPanel.add(Box.createHorizontalStrut(15));
    logInPanel.add(loginButton);
    logInPanel.add(Box.createVerticalStrut(15));
    logInPanel.setOpaque(false);
    logInPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
    logInPanel.setMaximumSize(new java.awt.Dimension(
        Integer.MAX_VALUE, logInPanel.getPreferredSize().height));
    add(logInPanel);

    signUpButton.addActionListener((e -> submit()));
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
    char[] password = passwordField.getPassword();
    char[] confirmPassword = confirmPasswordField.getPassword();

    try {
      signUpController.execute(
          usernameField.getText(), new String(password), nameField.getText(),
          zipCodeField.getText(), countryCodeField.getText(), new String(confirmPassword));
    } finally {
      Arrays.fill(password, '\0');
      Arrays.fill(confirmPassword, '\0');
      passwordField.setText("");
      confirmPasswordField.setText("");
    }
  }

  public void setSignUpController(SignUpController controller) {
    this.signUpController = controller;
  }

  public String getViewName() {
    return interface_adapter.ViewNames.SIGN_UP;
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    SignUpState state = signUpViewModel.getState();

    if (state.isSuccess()) {
      messageLabel.setForeground(new Color(0, 128, 0));
      messageLabel.setText("Account created successfully!");
    } else {
      messageLabel.setForeground((Color.RED));
      messageLabel.setText(state.getErrorMessage());
    }
  }

  public void setLoginAction(Runnable action) {
    loginButton.addActionListener(e -> action.run());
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
