
package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class LoginView extends JPanel
        implements PropertyChangeListener {

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    private final JButton loginButton = new JButton("Sign in");
    private final JButton registerButton = new JButton("Create Account");

    private final JLabel errorLabel = new JLabel(" ");

    private final LoginController loginController;
    private final LoginViewModel loginViewModel;

    public LoginView(LoginController loginController,
                     LoginViewModel loginViewModel,
                     Runnable openRegister) {

        this.loginController = loginController;
        this.loginViewModel = loginViewModel;

        loginViewModel.addPropertyChangeListener(this);

        setLayout(new GridBagLayout());
        setBackground(RoamlyStyle.BACKGROUND);

        JPanel form = RoamlyStyle.surface(new BorderLayout(), 30);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = RoamlyStyle.heading("Roamly", 32);

        JLabel subtitle = new JLabel("Sign in to plan your trips.");
        subtitle.setForeground(RoamlyStyle.MUTED);

        errorLabel.setForeground(Color.RED);

        form.add(title);
        form.add(subtitle);
        form.add(Box.createVerticalStrut(25));

        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(10));

        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(10));

        form.add(errorLabel);
        form.add(Box.createVerticalStrut(10));

        RoamlyStyle.primary(loginButton);

        form.add(loginButton);
        form.add(Box.createVerticalStrut(10));
        form.add(registerButton);

        RoamlyStyle.alignForm(form);
        add(form);

        loginButton.addActionListener(e -> attemptLogin());

        passwordField.addActionListener(e -> attemptLogin());
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());

        registerButton.addActionListener(e -> {
            clearFields();
            openRegister.run();
        });
    }

    private void attemptLogin() {
        loginController.execute(
                usernameField.getText(),
                new String(passwordField.getPassword()));

        passwordField.setText("");
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        LoginState state = loginViewModel.getState();

        if (state.isLoggedIn()) {
            clearFields();
        } else {
            errorLabel.setText(state.getErrorMessage());
        }
    }
}
