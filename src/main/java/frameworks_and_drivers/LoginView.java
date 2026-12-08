package frameworks_and_drivers;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;
import interface_adapter.register.RegisterViewModel;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JPanel implements LoginViewModelListener {
    private final LoginViewModel loginViewModel;
    private LoginController loginController = null;

    private final JTextField usernameOrEmailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    private final JButton loginButton = new JButton("Login");
    private final JButton registerButton = new JButton("Register");
    private final JButton forgotPasswordButton = new JButton("Forgot Password");


    public LoginView(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
        this.loginViewModel.addListener(this);

        final JLabel title = new JLabel("Login Screen");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(150, 0, 150, 0));
        this.add(title);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(new LabelTextPanel(new JLabel("Username/Email: "), this.usernameOrEmailField));
        this.add(new LabelTextPanel(new JLabel("Password: "), this.passwordField));

        this.add(Box.createVerticalStrut(70));
        JPanel buttons = new JPanel();
        buttons.add(loginButton);
        buttons.add(forgotPasswordButton);
        this.add(buttons);


        JPanel register = new JPanel();
        register.add(new JLabel("New User? "));
        register.add(this.registerButton);

        this.add(Box.createVerticalStrut(70));
        this.add(register);

        Component[] components = this.getComponents();

        for (int i = 1; i < components.length; i++) {
            components[i].setMaximumSize(components[i].getPreferredSize());
            ((JComponent) components[i]).setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        initializeListeners();
    }

    private void initializeListeners(){
        registerButton.addActionListener(e -> {
            loginController.switchToRegisterView();
        });

        loginButton.addActionListener(e -> {
            loginController.execute(usernameOrEmailField.getText(), passwordField.getPassword());
        });

        forgotPasswordButton.addActionListener(e -> {
            loginController.switchToForgotPasswordView();
        });
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }


    private void clearFields() {
        this.usernameOrEmailField.setText("");
        this.passwordField.setText("");
    }

    @Override
    public void stateChanged(){
        LoginState loginState = this.loginViewModel.getState();
        LoginState.LoginViewActions action = loginState.getAction();
        loginState.setAction(LoginState.LoginViewActions.NONE);

        switch (action){
            case CLEAR_FIELDS:
                clearFields();
                break;
            case MESSAGE:
                JOptionPane.showMessageDialog(this, loginState.getErrorMessage());
                break;
            case NONE:
                break;
        }
    }
}