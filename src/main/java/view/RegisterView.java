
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
        setBackground(RoamlyStyle.BACKGROUND);

        // Main split layout
        JPanel container = new JPanel(new GridLayout(1, 2, 0, 0));
        container.setPreferredSize(new Dimension(850, 480));
        container.setBackground(Color.WHITE);

        // LEFT SIDE: Roamly branding
        JPanel branding = new JPanel(new BorderLayout());
        branding.setBackground(RoamlyStyle.ACCENT);
        branding.setBorder(
            BorderFactory.createEmptyBorder(38, 32, 38, 32)
        );

        JLabel brand = new JLabel("Roamly");
        brand.setFont(new Font("SansSerif", Font.BOLD, 34));
        brand.setForeground(Color.WHITE);
        branding.add(brand, BorderLayout.NORTH);

        JPanel brandMessage = new JPanel();
        brandMessage.setLayout(
            new BoxLayout(brandMessage, BoxLayout.Y_AXIS)
        );
        brandMessage.setOpaque(false);

        JLabel icon = new JLabel("\u2708");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 45));
        icon.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("Go somewhere new.");
        tagline.setFont(new Font("SansSerif", Font.BOLD, 23));
        tagline.setForeground(Color.WHITE);

        JLabel description = new JLabel("Plan. Explore. Remember.");
        description.setFont(new Font("SansSerif", Font.PLAIN, 14));
        description.setForeground(new Color(231, 225, 255));

        brandMessage.add(icon);
        brandMessage.add(Box.createVerticalStrut(14));
        brandMessage.add(tagline);
        brandMessage.add(Box.createVerticalStrut(9));
        brandMessage.add(description);

        branding.add(brandMessage, BorderLayout.CENTER);

        // RIGHT SIDE: Registration form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(
            BorderFactory.createEmptyBorder(35, 48, 30, 48)
        );

        JLabel title = RoamlyStyle.heading("Create an account", 28);
        JLabel subtitle = new JLabel(
            "Start planning your next adventure."
        );
        subtitle.setForeground(RoamlyStyle.MUTED);

        errorLabel.setForeground(Color.RED);

        form.add(title);
        form.add(Box.createVerticalStrut(7));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(20));

        form.add(new JLabel("Username"));
        form.add(Box.createVerticalStrut(5));
        usernameField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );
        form.add(usernameField);
        form.add(Box.createVerticalStrut(12));

        form.add(new JLabel("Password"));
        form.add(Box.createVerticalStrut(5));
        passwordField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );
        form.add(passwordField);
        form.add(Box.createVerticalStrut(12));

        form.add(new JLabel("Confirm Password"));
        form.add(Box.createVerticalStrut(5));
        repeatPasswordField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );
        form.add(repeatPasswordField);
        form.add(Box.createVerticalStrut(8));

        form.add(errorLabel);
        form.add(Box.createVerticalStrut(12));

        RoamlyStyle.primary(registerButton);
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );
        form.add(registerButton);

        form.add(Box.createVerticalStrut(10));
        form.add(backButton);

        RoamlyStyle.alignForm(form);

        container.add(branding);
        container.add(form);
        add(container);

        registerButton.addActionListener(e -> attemptRegistration());

        repeatPasswordField.addActionListener(
                e -> attemptRegistration());
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> repeatPasswordField.requestFocusInWindow());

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
