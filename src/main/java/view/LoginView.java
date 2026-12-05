package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;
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
 * Changes: replaced the unused cancel button with a "Go to Sign Up" button; capitalised button
 * labels;
 * Enter key logs in; password box now stays in sync with the state; errors shown as popups;
 * Fields laid out with FormPanel so they line up
 */

/** The View for when the user is logging into the program. */
public class LoginView extends JPanel implements ActionListener, LoginViewModelListener {

    private final LoginViewModel loginViewModel;

    private final JTextField usernameInputField = new JTextField(15);

    private final JPasswordField passwordInputField = new JPasswordField(15);

    private final JButton logIn;
    private final JButton toSignup;
    private LoginController loginController = null;

    /**
     * Builds the Login screen.
     *
     * @param loginViewModel the Login screen's view model
     */
    public LoginView(LoginViewModel loginViewModel) {

        this.loginViewModel = loginViewModel;
        this.loginViewModel.addListener(this);

        final JLabel title = new JLabel("Login Screen");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final FormPanel form = new FormPanel();
        form.addRow("Username", usernameInputField);
        form.addRow("Password", passwordInputField);

        final JPanel buttons = new JPanel();
        logIn = new JButton("Log In");
        buttons.add(logIn);
        toSignup = new JButton("Go to Sign Up");
        buttons.add(toSignup);

        logIn.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(logIn)) {
                            final LoginState currentState = loginViewModel.getState();

                            loginController.execute(
                                    currentState.getUsername(), currentState.getPassword());
                        }
                    }
                });

        toSignup.addActionListener(evt -> loginController.switchToSignupView());
        // Pressing Enter in either field clicks Log In
        usernameInputField.addActionListener(evt -> logIn.doClick());
        passwordInputField.addActionListener(evt -> logIn.doClick());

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

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        passwordInputField
                .getDocument()
                .addDocumentListener(
                        new DocumentListener() {

                            private void documentListenerHelper() {
                                final LoginState currentState = loginViewModel.getState();
                                currentState.setPassword(
                                        new String(passwordInputField.getPassword()));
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

        this.add(title);
        this.add(form);
        this.add(buttons);
    }

    /**
     * React to a button click that results in evt.
     *
     * @param evt the ActionEvent to react to
     */
    public void actionPerformed(ActionEvent evt) {}

    @Override
    public void stateChanged() {
        final LoginState state = loginViewModel.getState();
        setFields(state);
        if (state.getLoginError() != null) {
            JOptionPane.showMessageDialog(this, state.getLoginError());
            state.setLoginError(null);
        }
    }

    private void setFields(LoginState state) {
        usernameInputField.setText(state.getUsername());
        passwordInputField.setText(state.getPassword());
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }
}
