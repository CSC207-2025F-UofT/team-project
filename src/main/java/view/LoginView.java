package view;

import interface_adapter.ViewNames;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;

public class LoginView extends JPanel implements PropertyChangeListener {
    private final LoginViewModel viewModel;
    private LoginController loginController;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    private final JButton loginButton = new JButton("Log In");
    private final JButton signUpButton = new JButton("Sign Up");

    private final JLabel messageLabel = new JLabel("");

    public LoginView(LoginViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        usernameField.setPreferredSize(new Dimension(300, 35));
        usernameField.setMaximumSize(new Dimension(300, 35));

        passwordField.setPreferredSize(new Dimension(300, 35));
        passwordField.setMaximumSize(new Dimension(300, 35));

        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Welcome Back");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(25));

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(usernameLabel);

        add(usernameField);
        add(Box.createVerticalStrut(12));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(passwordLabel);

        add(passwordField);
        add(Box.createVerticalStrut(20));

        add(loginButton);
        add(Box.createVerticalStrut(10));

        add(messageLabel);
        add(Box.createVerticalStrut(15));

        JLabel signUpLabel = new JLabel("Don't have a account ?");
        signUpLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(signUpLabel);

        add(signUpButton);

        loginButton.addActionListener(e -> submit());
        passwordField.addActionListener(e -> submit());

    }

    private void submit() {
        char[] password = passwordField.getPassword();

        try {
            loginController.execute(
                    usernameField.getText(), new String(password)
            );
        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    public void setLoginController(LoginController controller) {
        this.loginController = controller;
    }

    public void setSignUpAction(Runnable action) {
        signUpButton.addActionListener(e -> action.run());
    }

    public String getViewName() {
        return ViewNames.LOGIN;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        LoginState state = viewModel.getState();

        if (state.isSuccess()) {
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Login successful!");
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        }


    }
}
