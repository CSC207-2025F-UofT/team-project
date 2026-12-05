
package view;

import interface_adapter.register.RegisterController;
import interface_adapter.register.RegisterState;
import interface_adapter.register.RegisterViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class RegisterView extends JPanel
        implements PropertyChangeListener {

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField repeatPasswordField =
            new JPasswordField(20);

    private final JButton registerButton = new JButton("Register");
    private final JButton backButton = new JButton("Back to Login");

    private final JLabel errorLabel = new JLabel(" ");

    private final RegisterController registerController;
    private final RegisterViewModel registerViewModel;
    private final Runnable openLogin;

    public RegisterView(RegisterController registerController,
                        RegisterViewModel registerViewModel,
                        Runnable openLogin) {

        this.registerController = registerController;
        this.registerViewModel = registerViewModel;
        this.openLogin = openLogin;

        registerViewModel.addPropertyChangeListener(this);

        setLayout(new GridBagLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorLabel.setForeground(Color.RED);

        form.add(title);
        form.add(Box.createVerticalStrut(25));

        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(10));

        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(10));

        form.add(new JLabel("Confirm Password"));
        form.add(repeatPasswordField);
        form.add(Box.createVerticalStrut(10));

        form.add(errorLabel);
        form.add(Box.createVerticalStrut(10));

        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.add(registerButton);
        form.add(Box.createVerticalStrut(10));
        form.add(backButton);

        add(form);

        registerButton.addActionListener(e -> attemptRegistration());

        repeatPasswordField.addActionListener(
                e -> attemptRegistration());

        backButton.addActionListener(e -> {
            clearFields();
            openLogin.run();
        });
    }

    private void attemptRegistration() {
        registerController.execute(
                usernameField.getText(),
                new String(passwordField.getPassword()),
                new String(repeatPasswordField.getPassword()));

        passwordField.setText("");
        repeatPasswordField.setText("");
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        repeatPasswordField.setText("");
        errorLabel.setText(" ");
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        RegisterState state = registerViewModel.getState();

        if (state.isRegistered()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!");

            clearFields();
            openLogin.run();
        } else {
            errorLabel.setText(state.getErrorMessage());
        }
    }
}
