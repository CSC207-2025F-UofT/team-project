package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class LoginView extends JPanel implements LoginViewModelListener {
    private final LoginViewModel loginViewModel;
    private final LoginController loginController;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton loginButton = new JButton("Log in");
    private final JButton signupButton = new JButton("Create account");

    public LoginView(LoginViewModel loginViewModel, LoginController loginController) {
        this.loginViewModel = loginViewModel;
        this.loginController = loginController;
        this.loginViewModel.addListener(this);

        buildLayout();
        wireEvents();
    }

    private void buildLayout() {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("welcome to CUBLE");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        add(title, c);

        c.gridwidth = 1;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 1;
        add(new JLabel("Username"), c);
        c.gridx = 1;
        add(usernameField, c);

        c.gridx = 0;
        c.gridy = 2;
        add(new JLabel("Password"), c);
        c.gridx = 1;
        add(passwordField, c);

        errorLabel.setForeground(Color.RED);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        add(errorLabel, c);

        c.gridy = 4;
        c.anchor = GridBagConstraints.CENTER;
        add(loginButton, c);

        c.gridy = 5;
        add(signupButton, c);
    }

    private void wireEvents() {
        usernameField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> {
            loginViewModel.getState().setUsername(usernameField.getText());
        }));

        passwordField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> {
            // getPassword() returns char[]; getText() on a JPasswordField is deprecated.
            loginViewModel.getState().setPassword(new String(passwordField.getPassword()));
        }));

        loginButton.addActionListener(e -> submit());
        passwordField.addActionListener(e -> submit()); // Enter key in password field
        signupButton.addActionListener(e -> loginController.switchToSignupView());
    }

    private void submit() {
        LoginState state = loginViewModel.getState();
        loginController.execute(state.getUsername(), state.getPassword());
    }

    @Override
    public void loginStateChanged(LoginState state) {
        if (!usernameField.getText().equals(state.getUsername())) {
            usernameField.setText(state.getUsername());
        }
        passwordField.setText(state.getPassword());

        String error = state.getLoginError();
        errorLabel.setText(error == null ? " " : error);
    }

    /** Lets us react to any text change with a single lambda. */
    private static class SimpleDocumentListener implements DocumentListener {
        private final Runnable onChange;

        SimpleDocumentListener(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            onChange.run();
        }
    }
}