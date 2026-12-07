package view;

import interface_adapter.ViewNames;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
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
 * Displays the login interface and collects user credentials.
 */
public class LoginView extends JPanel implements PropertyChangeListener {
  private final LoginViewModel viewModel;
  private LoginController loginController;

  private final JTextField usernameField = new JTextField(20);
  private final JPasswordField passwordField = new JPasswordField(20);

  private final JButton loginButton = new JButton("Log In");
  private final JButton signUpButton = new JButton("Sign Up");

  private final JLabel messageLabel = new JLabel("");

  /**
   * Constructs the login view.
   *
   * @param viewModel the view model containing the login state
   */
  public LoginView(LoginViewModel viewModel) {
    this.viewModel = viewModel;
    viewModel.addPropertyChangeListener(this);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

    usernameField.setPreferredSize(new Dimension(300, 35));
    usernameField.setMaximumSize(new Dimension(300, 35));

    passwordField.setPreferredSize(new Dimension(300, 35));
    passwordField.setMaximumSize(new Dimension(300, 35));

    usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
    passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

    loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    Color darkest = Color.decode("#d45776");
    final Color lightest = Color.decode("#fffcfd");
    loginButton.setForeground(darkest);
    signUpButton.setForeground(darkest);


    JLabel title = new JLabel("Welcome Back");
    title.setFont(new Font("Apple Chancery", Font.BOLD, 30));
    title.setForeground(darkest);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    add(title);
    add(Box.createVerticalStrut(10));

    JLabel usernameLabel = new JLabel("Username");
    usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    usernameLabel.setForeground(darkest);

    JLabel passwordLabel = new JLabel("Password");
    passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    passwordLabel.setForeground(darkest);


    JPanel infoBox = new JPanel();
    infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
    infoBox.add(Box.createVerticalStrut(15));
    infoBox.add(usernameLabel);
    infoBox.add(usernameField);
    infoBox.add(Box.createVerticalStrut(12));
    infoBox.add(passwordLabel);
    infoBox.add(passwordField);
    infoBox.add(Box.createVerticalStrut(15));
    infoBox.add(loginButton);
    infoBox.add(Box.createVerticalStrut(10));
    infoBox.add(messageLabel);
    infoBox.add(Box.createVerticalStrut(10));
    infoBox.setBackground(lightest);
    infoBox.setMaximumSize(new java.awt.Dimension(
        Integer.MAX_VALUE, infoBox.getPreferredSize().height));
    infoBox.setBorder(BorderFactory.createLineBorder(darkest, 3, true));
    add(infoBox);

    JLabel signUpLabel = new JLabel("Don't have an account ?");
    signUpLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    signUpLabel.setForeground(Color.decode("#9c4359"));

    JPanel signUpBox = new JPanel();
    signUpBox.setLayout(new BoxLayout(signUpBox, BoxLayout.X_AXIS));
    signUpBox.add(Box.createVerticalStrut(15));
    signUpBox.add(signUpLabel);
    signUpBox.add(Box.createHorizontalStrut(15));
    signUpBox.add(signUpButton);
    signUpBox.add(Box.createVerticalStrut(15));
    signUpBox.setOpaque(false);
    signUpBox.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
    signUpBox.setMaximumSize(new java.awt.Dimension(
        Integer.MAX_VALUE, signUpBox.getPreferredSize().height));
    add(signUpBox);

    loginButton.addActionListener(e -> submit());
    passwordField.addActionListener(e -> submit());

  }

  private void submit() {
    char[] password = passwordField.getPassword();

    try {
      loginController.execute(
          usernameField.getText(), new String(password)
      );
    } finally {
      Arrays.fill(password, '\0');
      passwordField.setText("");
    }
  }

  public void setLoginController(LoginController controller) {
    this.loginController = controller;
  }

  public void setSignUpAction(Runnable action) {
    signUpButton.addActionListener(e -> action.run());
  }

  public String getViewName() {
    return ViewNames.LOGIN;
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    LoginState state = viewModel.getState();

    if (state.isSuccess()) {
      messageLabel.setForeground(Color.GREEN);
      messageLabel.setText("Login successful!");
    } else {
      messageLabel.setForeground(Color.RED);
      messageLabel.setText(state.getErrorMessage());
    }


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
