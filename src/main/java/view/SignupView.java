package view;

import adapters.signup.SignupController;
import adapters.signup.SignupViewModel;

import javax.swing.*;
import java.awt.*;

/**
 * The View for the Signup Use Case.
 */
public class SignupView extends JFrame {
    private final SignupController controller;
    private final SignupViewModel viewModel;

    private final JTextField emailField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JButton signupButton = new JButton("Sign Up");
    private final JLabel statusLabel = new JLabel(" ");

    public SignupView(SignupController controller, SignupViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;
        setupUI();
    }

    private void setupUI() {
        setTitle("Sign Up");
        setLayout(new GridLayout(3, 2, 5, 5));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        add(new JLabel("Email:")); add(emailField);
        add(new JLabel("Password:")); add(passwordField);
        add(signupButton); add(statusLabel);

        signupButton.addActionListener(e -> {
            // View talks to Controller
            controller.execute(emailField.getText(), new String(passwordField.getPassword()));
            updateViewFromViewModel(); // Update UI based on presenter's changes
        });
        pack();
    }

    private void updateViewFromViewModel() {
        // View reads from ViewModel
        statusLabel.setText(viewModel.getStatusMessage());
    }
}