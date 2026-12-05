package view;

import adapters.ViewManagerModel;
import adapters.login.LoginController;
import adapters.login.LoginState;
import adapters.login.LoginViewModel;
import adapters.signup.SignupState;
import adapters.signup.SignupViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class LoginView extends JPanel implements ActionListener, PropertyChangeListener {
    public final String viewName = "Log in";

    private final LoginViewModel loginViewModel;
    private final SignupViewModel signupViewModel;
    private final JTextField usernameInputField = new JTextField(15);
    private final JPasswordField passwordInputField = new JPasswordField(15);
    private final LoginController loginController;
    private final ViewManagerModel viewManagerModel;
    private final JButton Login;
    private final JButton Signup;

    public LoginView(LoginController controller, LoginViewModel loginViewModel, SignupViewModel signupViewModel, ViewManagerModel viewManagerModel) {

        this.setLayout(new GridBagLayout());
        this.loginController = controller;
        this.loginViewModel = loginViewModel;
        this.signupViewModel = signupViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loginViewModel.addPropertyChangeListener(this);

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.gridx = GridBagConstraints.RELATIVE;
        constraints.gridy = GridBagConstraints.RELATIVE;
        constraints.anchor = GridBagConstraints.CENTER;

        JPanel title = new JPanel();
        title.add(new JLabel(this.loginViewModel.TITLE_LABEL));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel usernameInput = new JPanel();
        usernameInput.add(new JLabel(this.loginViewModel.USERNAME_LABEL));
        usernameInput.add(usernameInputField);

        JPanel passwordInput = new JPanel();
        passwordInput.add(new JLabel(this.loginViewModel.PASSWORD_LABEL));
        passwordInput.add(passwordInputField);

        JPanel buttons = new JPanel();
        Login = new JButton(LoginViewModel.Login_BUTTON_LABEL);
        buttons.add(Login);
        Signup = new JButton(LoginViewModel.Signup_BUTTON_LABEL);
        buttons.add(Signup);
        Signup.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(Signup)) {
                            SignupState signupState = signupViewModel.getState();
                            if(signupState.getUsernameError() != null)
                            {
                                signupState.setUsernameError(null);
                            }
                            signupViewModel.setState(signupState);
                            signupViewModel.firePropertyChanged();
                            viewManagerModel.setActiveView(signupViewModel.getViewName());
                            viewManagerModel.firePropertyChanged();
                        }
                    }
                });
        Login.addActionListener(e ->
                {
                    if (e.getSource().equals(Login)) {
                        LoginState currentState = loginViewModel.getState();
                        if(currentState.getUsername().isEmpty() || currentState.getPassword().isEmpty()) {
                            JOptionPane.showMessageDialog(this,"Please fill in all fields.");
                        }
                        else {
                            loginController.execute(currentState.getUsername(), currentState.getPassword());
                        }
                    }
                }
        );


        usernameInputField.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                LoginState currentState = loginViewModel.getState();
                currentState.setUsername(usernameInputField.getText() + e.getKeyChar());
                loginViewModel.setState(currentState);
            }

            @Override
            public void keyPressed(KeyEvent e) {
            }

            @Override
            public void keyReleased(KeyEvent e) {
            }
        });

        passwordInputField.addKeyListener(
                new KeyListener() {
                    @Override
                    public void keyTyped(KeyEvent e) {
                        LoginState currentState = loginViewModel.getState();
                        currentState.setPassword(passwordInputField.getText() + e.getKeyChar());
                        loginViewModel.setState(currentState);
                    }

                    @Override
                    public void keyPressed(KeyEvent e) {
                    }

                    @Override
                    public void keyReleased(KeyEvent e) {
                    }
                });

        main.add(title);
        main.add(usernameInput);
        main.add(passwordInput);
        main.add(buttons);
        this.add(main);
    }

    public void actionPerformed(ActionEvent evt) {
        System.out.println("Click " + evt.getActionCommand());
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        LoginState state = (LoginState) evt.getNewValue();

        if (state.getUsernameError() != null) {
            JOptionPane.showMessageDialog(this, state.getUsernameError());
        }
        if (state.getPasswordError() != null) {
            JOptionPane.showMessageDialog(this, state.getPasswordError());
        }
    }

    private void setFields(LoginState state) {
        if (state.getUsernameError() == null) {
            usernameInputField.setText(state.getUsername());
        }
        else {
            usernameInputField.setText("");
        }
        passwordInputField.setText("");
    }

}