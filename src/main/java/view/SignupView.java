package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.signup.SignupViewModelListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** The View for the Signup Use Case. */
public class SignupView extends JPanel implements ActionListener, SignupViewModelListener {

  private final SignupViewModel signupViewModel;
  private final JTextField usernameInputField = new JTextField(15);
  private final JPasswordField passwordInputField = new JPasswordField(15);
  private final JPasswordField repeatPasswordInputField = new JPasswordField(15);
  private SignupController signupController = null;

  private final JButton signUp;
  private final JButton cancel;
  private final JButton toLogin;

  public SignupView(SignupViewModel signupViewModel) {
    this.signupViewModel = signupViewModel;
    signupViewModel.addListener(this);

    toLogin = new JButton(SignupViewModel.TO_LOGIN_BUTTON_LABEL);
    signUp = new JButton(SignupViewModel.SIGNUP_BUTTON_LABEL);
    cancel = new JButton(SignupViewModel.CANCEL_BUTTON_LABEL);

    signUp.addActionListener(
        // This creates an anonymous subclass of ActionListener and instantiates it.
        new ActionListener() {
          public void actionPerformed(ActionEvent evt) {
            if (evt.getSource().equals(signUp)) {
              final SignupState currentState = signupViewModel.getState();

              signupController.execute(
                  currentState.getUsername(),
                  currentState.getPassword(),
                  currentState.getRepeatPassword());
            }
          }
        });

    toLogin.addActionListener(
        new ActionListener() {
          public void actionPerformed(ActionEvent evt) {
            signupController.switchToLoginView();
          }
        });

    cancel.addActionListener(this);

    addUsernameListener();
    addPasswordListener();
    addRepeatPasswordListener();

    final AuthCard card =
        new AuthCard("Create your account", "Sign up to start planning trips together.");
    card.addField(SignupViewModel.USERNAME_LABEL, usernameInputField);
    card.addField(SignupViewModel.PASSWORD_LABEL, passwordInputField);
    card.addField(SignupViewModel.REPEAT_PASSWORD_LABEL, repeatPasswordInputField);
    card.addPrimary(signUp);
    card.addSecondary(toLogin, cancel);
    this.setOpaque(false);
    this.setLayout(new BorderLayout());
    this.add(card, BorderLayout.CENTER);
  }

  private void addUsernameListener() {
    usernameInputField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {

              private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setUsername(usernameInputField.getText());
                signupViewModel.setState(currentState);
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
  }

  private void addPasswordListener() {
    passwordInputField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {

              private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setPassword(new String(passwordInputField.getPassword()));
                signupViewModel.setState(currentState);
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
  }

  private void addRepeatPasswordListener() {
    repeatPasswordInputField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {

              private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setRepeatPassword(new String(repeatPasswordInputField.getPassword()));
                signupViewModel.setState(currentState);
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
  }

  @Override
  public void actionPerformed(ActionEvent evt) {
    JOptionPane.showMessageDialog(this, "Cancel not implemented yet.");
  }

  @Override
  public void stateChanged() {
    if (signupViewModel.getState().getUsernameError() != null) {
      JOptionPane.showMessageDialog(this, signupViewModel.getState().getUsernameError());
    }
  }

  public void setSignupController(SignupController controller) {
    this.signupController = controller;
  }
}
