package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;

/** The View for when the user is logging into the program. */
public class LoginView extends JPanel implements LoginViewModelListener {

  private static final Color TEXT_COLOR = new Color(35, 40, 45);
  private static final Color ERROR_COLOR = new Color(180, 35, 35);

  private final LoginViewModel loginViewModel;

  private final JTextField usernameInputField = new JTextField(15);
  private final JPasswordField passwordInputField = new JPasswordField(15);
  private final JLabel loginErrorField = new JLabel(" ");

  private LoginController loginController = null;

  /**
   * Creates the login view.
   *
   * @param loginViewModel the view model backing this view
   * @param showSignupView callback that switches to the signup view (used by Cancel)
   */
  public LoginView(LoginViewModel loginViewModel, Runnable showSignupView) {
    this.loginViewModel = loginViewModel;
    this.loginViewModel.addListener(this);

    final JLabel title = new JLabel("Log in");
    title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
    title.setForeground(TEXT_COLOR);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    loginErrorField.setForeground(ERROR_COLOR);
    loginErrorField.setAlignmentX(Component.CENTER_ALIGNMENT);

    final LabelTextPanel usernameInfo =
        new LabelTextPanel(new JLabel("Username"), usernameInputField);
    final LabelTextPanel passwordInfo =
        new LabelTextPanel(new JLabel("Password"), passwordInputField);
    usernameInfo.setBackground(Color.WHITE);
    passwordInfo.setBackground(Color.WHITE);

    final JButton logIn = new JButton("Log in");
    final JButton cancel = new JButton("Cancel");
    final JPanel buttons = new JPanel();
    buttons.setBackground(Color.WHITE);
    buttons.add(logIn);
    buttons.add(cancel);

    logIn.addActionListener(
        evt -> {
          if (loginController != null) {
            final LoginState currentState = loginViewModel.getState();
            loginController.execute(currentState.getUsername(), currentState.getPassword());
          }
        });
    cancel.addActionListener(evt -> showSignupView.run());

    onChange(
        usernameInputField,
        () -> {
          final LoginState currentState = loginViewModel.getState();
          currentState.setUsername(usernameInputField.getText());
          loginViewModel.setState(currentState);
        });
    onChange(
        passwordInputField,
        () -> {
          final LoginState currentState = loginViewModel.getState();
          currentState.setPassword(new String(passwordInputField.getPassword()));
          loginViewModel.setState(currentState);
        });

    final JPanel column = new JPanel();
    column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
    column.setBackground(Color.WHITE);
    column.add(title);
    column.add(Box.createVerticalStrut(14));
    column.add(usernameInfo);
    column.add(passwordInfo);
    column.add(loginErrorField);
    column.add(buttons);

    setLayout(new GridBagLayout());
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    add(column);
  }

  /** Runs the action whenever the text of the field changes. */
  private static void onChange(JTextComponent field, Runnable action) {
    field
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {
              @Override
              public void insertUpdate(DocumentEvent e) {
                action.run();
              }

              @Override
              public void removeUpdate(DocumentEvent e) {
                action.run();
              }

              @Override
              public void changedUpdate(DocumentEvent e) {
                action.run();
              }
            });
  }

  @Override
  public void stateChanged() {
    final LoginState state = loginViewModel.getState();
    usernameInputField.setText(state.getUsername());
    passwordInputField.setText(state.getPassword());
    loginErrorField.setText(state.getLoginError() == null ? " " : state.getLoginError());
  }

  public void setLoginController(LoginController loginController) {
    this.loginController = loginController;
  }
}
