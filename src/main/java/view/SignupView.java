package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.signup.SignupViewModelListener;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: Enter key signs up; screen clears after sign up; removed the unimplemented Cancel
 * button; Sign Up button before Go to Log In; fields laid out with FormPanel so they line up.
 */

/** The View for the Signup Use Case. */
public class SignupView extends JPanel implements ActionListener, SignupViewModelListener {

    private final SignupViewModel signupViewModel;
    private final JTextField usernameInputField = new JTextField(15);
    private final JPasswordField passwordInputField = new JPasswordField(15);
    private final JPasswordField repeatPasswordInputField = new JPasswordField(15);
    private SignupController signupController = null;

    private final JButton signUp;
    private final JButton toLogin;

    /**
     * Builds the Signup screen.
     *
     * @param signupViewModel the Signup screen's view model
     */
    public SignupView(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
        signupViewModel.addListener(this);

        final JLabel title = new JLabel(SignupViewModel.TITLE_LABEL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final FormPanel form = new FormPanel();
        form.addRow(SignupViewModel.USERNAME_LABEL, usernameInputField);
        form.addRow(SignupViewModel.PASSWORD_LABEL, passwordInputField);
        form.addRow(SignupViewModel.REPEAT_PASSWORD_LABEL, repeatPasswordInputField);

        final JPanel buttons = new JPanel();
        signUp = new JButton(SignupViewModel.SIGNUP_BUTTON_LABEL);
        buttons.add(signUp);
        toLogin = new JButton(SignupViewModel.TO_LOGIN_BUTTON_LABEL);
        buttons.add(toLogin);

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

        addUsernameListener();
        addPasswordListener();
        addRepeatPasswordListener();

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(title);
        this.add(form);
        this.add(buttons);

        // Pressing Enter in any field clicks Sign Up
        usernameInputField.addActionListener(evt -> signUp.doClick());
        passwordInputField.addActionListener(evt -> signUp.doClick());
        repeatPasswordInputField.addActionListener(evt -> signUp.doClick());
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
                                currentState.setPassword(
                                        new String(passwordInputField.getPassword()));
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
                                currentState.setRepeatPassword(
                                        new String(repeatPasswordInputField.getPassword()));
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
    public void actionPerformed(ActionEvent evt) {}

    @Override
    public void stateChanged() {
        final SignupState state = signupViewModel.getState();
        usernameInputField.setText(state.getUsername());
        passwordInputField.setText(state.getPassword());
        repeatPasswordInputField.setText(state.getRepeatPassword());
        if (state.getUsernameError() != null) {
            JOptionPane.showMessageDialog(this, state.getUsernameError());
            state.setUsernameError(null);
        }
    }

    public void setSignupController(SignupController controller) {
        this.signupController = controller;
    }
}
