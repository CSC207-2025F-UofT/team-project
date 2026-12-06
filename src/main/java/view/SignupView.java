package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupViewModel;

/**
 * Displays the registration form.
 */
public class SignupView extends JPanel {
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmationField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");

    /**
     * Creates the registration page.
     *
     * @param viewModel the registration display state
     * @param controller the registration controller
     * @param viewManagerModel the page navigation model
     */
    public SignupView(
            SignupViewModel viewModel,
            SignupController controller,
            ViewManagerModel viewManagerModel) {
        setLayout(new BorderLayout(10, 10));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        add(new JLabel("Create an Account"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.add(new JLabel("Display name"));
        form.add(nameField);
        form.add(new JLabel("Email"));
        form.add(emailField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(new JLabel("Confirm password"));
        form.add(confirmationField);
        add(form, BorderLayout.CENTER);

        JButton signupButton = new JButton("Sign Up");
        JButton backButton = new JButton("Back to Login");

        JPanel buttons = new JPanel();
        buttons.add(signupButton);
        buttons.add(backButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(errorLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        viewModel.addListener(() -> {
            String error = viewModel.getState().getErrorMessage();
            errorLabel.setText(error.isEmpty() ? " " : error);

            if (error.isEmpty()) {
                clearPasswords();
            }
        });

        signupButton.addActionListener(event -> {
            char[] password = passwordField.getPassword();
            char[] confirmation = confirmationField.getPassword();

            try {
                controller.execute(
                        nameField.getText(),
                        emailField.getText(),
                        new String(password),
                        new String(confirmation));
            }
            finally {
                Arrays.fill(password, '\0');
                Arrays.fill(confirmation, '\0');
            }
        });

        backButton.addActionListener(event -> {
            clearPasswords();
            viewModel.getState().setErrorMessage("");
            viewModel.notifyStateChanged();
            viewManagerModel.setState(LoginViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });
    }

    /**
     * Clears password input fields.
     */
    private void clearPasswords() {
        passwordField.setText("");
        confirmationField.setText("");
    }
}