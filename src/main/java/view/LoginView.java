package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** The View for when the user is logging into the program. */
public class LoginView extends JPanel implements ActionListener, LoginViewModelListener {

  private final LoginViewModel loginViewModel;

  private final JTextField usernameInputField = new JTextField(15);
  private final JLabel loginErrorField = new JLabel();

  private final JPasswordField passwordInputField = new JPasswordField(15);

  private final JButton logIn;
  private final JButton cancel;
  private LoginController loginController = null;

  public LoginView(LoginViewModel loginViewModel) {

    this.loginViewModel = loginViewModel;
    this.loginViewModel.addListener(this);

    logIn = new JButton("Log in");
    cancel = new JButton("Cancel");

    logIn.addActionListener(
        new ActionListener() {
          public void actionPerformed(ActionEvent evt) {
            if (evt.getSource().equals(logIn)) {
              final LoginState currentState = loginViewModel.getState();

              loginController.execute(currentState.getUsername(), currentState.getPassword());
            }
          }
        });

    cancel.addActionListener(this);

    usernameInputField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {

              private void documentListenerHelper() {
                final LoginState currentState = loginViewModel.getState();
                currentState.setUsername(usernameInputField.getText());
                loginViewModel.setState(currentState);
              }

              @Override
              public void insertUpdate(DocumentEvent e) {
                documentListenerHelper();
              }

              @Override
              public void removeUpdate(DocumentEvent e) {
                documentListenerHelper();
              }

              @Override
              public void changedUpdate(DocumentEvent e) {
                documentListenerHelper();
              }
            });

    passwordInputField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {

              private void documentListenerHelper() {
                final LoginState currentState = loginViewModel.getState();
                currentState.setPassword(new String(passwordInputField.getPassword()));
                loginViewModel.setState(currentState);
              }

              @Override
              public void insertUpdate(DocumentEvent e) {
                documentListenerHelper();
              }

              @Override
              public void removeUpdate(DocumentEvent e) {
                documentListenerHelper();
              }

              @Override
              public void changedUpdate(DocumentEvent e) {
                documentListenerHelper();
              }
            });

    final AuthCard card =
        new AuthCard("Welcome back", "Log in to plan your next trip together.");
    card.addField("Username", usernameInputField);
    card.addField("Password", passwordInputField);
    card.addMessage(loginErrorField);
    card.addPrimary(logIn);
    card.addSecondary(cancel);
    this.setOpaque(false);
    this.setLayout(new BorderLayout());
    this.add(card, BorderLayout.CENTER);
  }

  /**
   * React to a button click that results in evt.
   *
   * @param evt the ActionEvent to react to
   */
  public void actionPerformed(ActionEvent evt) {
    System.out.println("Click " + evt.getActionCommand());
  }

  @Override
  public void stateChanged() {
    setFields(loginViewModel.getState());
    loginErrorField.setText(loginViewModel.getState().getLoginError());
  }

  private void setFields(LoginState state) {
    usernameInputField.setText(state.getUsername());
    passwordInputField.setText(state.getPassword());
  }

  public void setLoginController(LoginController loginController) {
    this.loginController = loginController;
  }
}
