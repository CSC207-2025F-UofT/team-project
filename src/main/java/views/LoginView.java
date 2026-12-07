package views;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginViewModelListener;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Dimension;

public class LoginView extends JPanel implements LoginViewModelListener {
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    private final JLabel errorField = new JLabel();

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    private LoginController loginController = null;

    public LoginView(LoginViewModel loginViewModel, ViewManagerModel viewManagerModel) {
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loginViewModel.addListener(this);

        JPanel usernamePanel = new JPanel();
        JPanel passwordPanel = new JPanel();
        JPanel buttonPanel = new JPanel();

        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.Y_AXIS));
        usernamePanel.add(new JLabel("Username"));
        usernamePanel.add(usernameField);
        usernamePanel.setMaximumSize(usernamePanel.getPreferredSize());
        usernamePanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        passwordField.setEchoChar('*');

        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.Y_AXIS));
        passwordPanel.add(new JLabel("Password"));
        passwordPanel.add(passwordField);
        passwordPanel.setMaximumSize(passwordPanel.getPreferredSize());
        errorField.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        passwordPanel.add(errorField);
        passwordPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        final JButton login = new JButton("Log In");
        final JButton signup = new JButton("Sign Up");
        final JButton back = new JButton("Back");

        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.add(back);
        buttonPanel.add(login);
        buttonPanel.add(signup);
        buttonPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(Box.createVerticalStrut(100));
        this.add(usernamePanel);
        this.add(Box.createVerticalStrut(20));
        this.add(passwordPanel);
        this.add(Box.createVerticalStrut(10));
        this.add(errorField);
        this.add(Box.createVerticalStrut(20));
        this.add(buttonPanel);

        login.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String password = new String(passwordField.getPassword());
                final LoginState state = loginViewModel.getState();

                state.setUsername(usernameField.getText());
                state.setPassword(password);

                loginViewModel.setState(state);

                loginController.execute(state.getUsername(), state.getPassword());
            }
        });

        back.addActionListener(e -> {
            clear();
            viewManagerModel.setState("Start View");
            viewManagerModel.notifyViewChanged();
        });

        signup.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewManagerModel.setState("signup");
                viewManagerModel.notifyViewChanged();

                loginViewModel.setState(new LoginState());
                loginViewModel.notifyStateChanged();
            }
        });

    }

    private void clear() {
        loginViewModel.setState(new LoginState());
        loginViewModel.notifyStateChanged();
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }

    @Override
    public void stateChanged() {
        final LoginState state = loginViewModel.getState();
        usernameField.setText(state.getUsername());
        passwordField.setText(state.getPassword());
        errorField.setText(state.getErrorMessage());
    }

}
