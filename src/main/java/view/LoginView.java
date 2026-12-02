package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.Objects;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.BorderFactory;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;

/**
 * Displays the login form.
 */
public class LoginView extends JPanel
        implements LoginViewModelListener {

    private final LoginViewModel viewModel;
    private final LoginController controller;

    private final JTextField emailField = new JTextField(25);
    private final JPasswordField passwordField =
            new JPasswordField(25);
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton loginButton = new JButton("Log In");

    public LoginView(LoginViewModel viewModel,
                     LoginController controller) {
        this.viewModel = Objects.requireNonNull(viewModel);
        this.controller = Objects.requireNonNull(controller);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel titleLabel = new JLabel("Log In");
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);
        add(formPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.add(errorLabel, BorderLayout.CENTER);
        bottomPanel.add(loginButton, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(event -> submitLogin());
        passwordField.addActionListener(event -> submitLogin());

        viewModel.addListener(this);
        stateChanged();
    }

    private void submitLogin() {
        String email = emailField.getText();
        viewModel.getState().setEmail(email);

        char[] password = passwordField.getPassword();
        passwordField.setText("");

        try {
            controller.execute(email, new String(password));
        }
        finally {
            Arrays.fill(password, '\0');
        }
    }

    @Override
    public void stateChanged() {
        LoginState state = viewModel.getState();
        emailField.setText(state.getEmail());

        String errorMessage = state.getErrorMessage();
        errorLabel.setText(
                errorMessage == null || errorMessage.isEmpty()
                        ? " " : errorMessage);
    }
}