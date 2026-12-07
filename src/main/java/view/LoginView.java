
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

        JPanel container = new JPanel(new GridLayout(1, 2, 0, 0));
        container.setPreferredSize(new Dimension(850, 480));
        container.setBackground(Color.WHITE);

        // Left: Roamly branding
        JPanel branding = new JPanel(new BorderLayout());
        branding.setBackground(RoamlyStyle.ACCENT);
        branding.setBorder(BorderFactory.createEmptyBorder(38, 32, 38, 32));

        JLabel brand = new JLabel("Roamly");
        brand.setFont(new Font("SansSerif", Font.BOLD, 34));
        brand.setForeground(Color.WHITE);
        branding.add(brand, BorderLayout.NORTH);

        JPanel brandMessage = new JPanel();
        brandMessage.setLayout(new BoxLayout(brandMessage, BoxLayout.Y_AXIS));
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

        // Right: login form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(55, 48, 45, 48));

        JLabel title = RoamlyStyle.heading("Welcome back", 29);
        JLabel subtitle = new JLabel("Sign in to continue your journey.");
        subtitle.setForeground(RoamlyStyle.MUTED);

        errorLabel.setForeground(Color.RED);

        form.add(title);
        form.add(Box.createVerticalStrut(8));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(30));

        form.add(new JLabel("Username"));
        form.add(Box.createVerticalStrut(7));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(18));

        form.add(new JLabel("Password"));
        form.add(Box.createVerticalStrut(7));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(12));

        form.add(errorLabel);
        form.add(Box.createVerticalStrut(18));

        RoamlyStyle.primary(loginButton);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        form.add(loginButton);

        form.add(Box.createVerticalStrut(12));
        form.add(registerButton);

        RoamlyStyle.alignForm(form);

        container.add(branding);
        container.add(form);
        add(container);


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
