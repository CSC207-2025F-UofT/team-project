package view;

import javax.swing.*;
import java.awt.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;
import interface_adapter.login.LoginController;

public class LoginView extends JPanel implements LoginViewModelListener {

    private final LoginViewModel loginViewModel;
    private LoginController loginController = null;

    private final JTextField usernameField;
    private final JPasswordField passwordField;

    private final JButton login;
    private final JButton signup;


    public LoginView(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
        this.loginViewModel.addListener(this);

        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        login = new JButton("Login");
        signup = new JButton("Don't have an account? Sign up");

        addUsernameListener();
        addPasswordListener();

        // Form fields
        form.add(new JLabel("Username:"));
        form.add(usernameField);

        form.add(new JLabel("Password:"));
        form.add(passwordField);

        form.add(signup);
        form.add(login);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.add(form);

        add(topPanel, BorderLayout.NORTH);

        // Add listener to "Don't have an account? Sign up"
        signup.addActionListener(event -> {
            loginController.switchToSignupView();
        });

        // Add listener to Login button
        login.addActionListener(event -> {
            final LoginState currentState = loginViewModel.getState();

            loginController.execute(
                    currentState.getUsername(),
                    currentState.getPassword()
            );
        });
    }

    /**
     *  Login state update when username is changed
     */
    private void addUsernameListener(){
        usernameField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper(){
                final LoginState currentState = loginViewModel.getState();
                currentState.setUsername(usernameField.getText());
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
    }
    /**
     * Updates the login state whenever the password field changes.
     */
    private void addPasswordListener() {
        passwordField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper() {
                final LoginState currentState = loginViewModel.getState();
                currentState.setPassword(new String(passwordField.getPassword()));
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
    }

    @Override
    public void stateChanged() {
        final LoginState loginState = loginViewModel.getState();

        setFields(loginState);

        if (loginState.getLoginError() != null) {
            JOptionPane.showMessageDialog(this, loginState.getLoginError());
            loginState.setLoginError(null);
        }
    }

    private void setFields(LoginState loginState) {
        usernameField.setText(loginState.getUsername());
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }
}
