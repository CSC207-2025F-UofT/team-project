package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

/**
 * The View for when the user is logging into the program.
 */
public class LoginView extends JPanel implements LoginViewModelListener {

    private final LoginViewModel loginViewModel;

    private final JTextField usernameInputField = new JTextField(15);
    private final JLabel loginErrorField = new JLabel();
    private final JPasswordField passwordInputField = new JPasswordField(15);

    private final JButton logIn;
    private final JButton signUp;

    private LoginController loginController = null;

    public LoginView(LoginViewModel loginViewModel) {

        this.loginViewModel = loginViewModel;
        this.loginViewModel.addListener(this);

        final JLabel title = new JLabel("Login Screen");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel usernameInfo = new LabelTextPanel(
                new JLabel("Username"), usernameInputField);

        final LabelTextPanel passwordInfo = new LabelTextPanel(
                new JLabel("Password"), passwordInputField);

        final JPanel buttons = new JPanel();

        logIn = new JButton("Log in");
        buttons.add(logIn);

        signUp = new JButton("Sign up");
        buttons.add(signUp);

        logIn.addActionListener(evt -> {
            final LoginState currentState = loginViewModel.getState();

            loginController.execute(
                    currentState.getUsername(),
                    currentState.getPassword()
            );
        });

        signUp.addActionListener(evt ->
                loginController.switchToSignupView()
        );

        usernameInputField.getDocument().addDocumentListener(
                new DocumentListener() {

                    private void documentListenerHelper() {
                        final LoginState currentState = loginViewModel.getState();
                        currentState.setUsername(usernameInputField.getText());
                        loginViewModel.setState(currentState);
                    }

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        documentListenerHelper();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        documentListenerHelper();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        documentListenerHelper();
                    }
                }
        );

        passwordInputField.getDocument().addDocumentListener(
                new DocumentListener() {

                    private void documentListenerHelper() {
                        final LoginState currentState = loginViewModel.getState();
                        currentState.setPassword(
                                new String(passwordInputField.getPassword()));
                        loginViewModel.setState(currentState);
                    }

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        documentListenerHelper();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        documentListenerHelper();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        documentListenerHelper();
                    }
                }
        );

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(title);
        this.add(usernameInfo);
        this.add(loginErrorField);
        this.add(passwordInfo);
        this.add(buttons);
    }

    @Override
    public void stateChanged() {
        setFields(loginViewModel.getState());
        loginErrorField.setText(loginViewModel.getState().getLoginError());
    }

    private void setFields(LoginState state) {
        usernameInputField.setText(state.getUsername());
        passwordInputField.setText(state.getPassword());
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }
}