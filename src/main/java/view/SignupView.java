package view;

import adapters.ViewManagerModel;
import adapters.login.LoginState;
import adapters.login.LoginViewModel;
import adapters.login.LoginState;
import adapters.login.LoginViewModel;
import adapters.signup.SignupController;
import adapters.signup.SignupState;
import adapters.signup.SignupViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The View for the Signup Use Case.
 */
public class SignupView extends JFrame implements PropertyChangeListener {
    public final String viewName = "Sign Up";

    private final SignupViewModel signupViewModel;
    private final LoginViewModel loginViewModel;
    private final JTextField usernameInputField = new JTextField(15);
    private final JPasswordField passwordInputField = new JPasswordField(15);
    private final JPasswordField repeatPasswordInputField = new JPasswordField(15);
    private final SignupController signupController;
    private final ViewManagerModel viewManagerModel;
    private final JButton Signup;
    private final JButton Login;


    public SignupView(SignupController controller, SignupViewModel signupViewModel) {
        this.signupController = controller;
        this.signupViewModel = signupViewModel;
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
        this.signupViewModel.addPropertyChangeListener(this);
        this.setLayout(new GridBagLayout());
        JLabel title = new JLabel(SignupViewModel.TITLE_LABEL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.gridx = GridBagConstraints.RELATIVE;
        constraints.gridy = GridBagConstraints.RELATIVE;
        constraints.anchor = GridBagConstraints.CENTER;

        JPanel usernameInput = new JPanel();
        usernameInput.add(new JLabel(SignupViewModel.USERNAME_LABEL));
        usernameInput.add(usernameInputField);

        JPanel passwordInput = new JPanel();
        passwordInput.add(new JLabel(SignupViewModel.PASSWORD_LABEL));
        passwordInput.add(passwordInputField);

        JPanel repeatPasswordInput = new JPanel();
        repeatPasswordInput.add(new JLabel(SignupViewModel.REPEAT_PASSWORD_LABEL));
        repeatPasswordInput.add(repeatPasswordInputField);

        JPanel buttons = new JPanel();
        Signup = new JButton(SignupViewModel.Signup_BUTTON_LABEL);
        buttons.add(Signup);
        Login = new JButton(SignupViewModel.Login_BUTTON_LABEL);
        buttons.add(Login);
        Login.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(Login)) {
                            LoginState loginState = SignupView.this.loginViewModel.getState();
                            if (loginState.getUsernameError() != null) {
                                loginState.setUsernameError(null);
                            }
                            if (loginState.getPasswordError() != null) {
                                loginState.setPasswordError(null);
                            }
                            SignupView.this.loginViewModel.setState(loginState);
                            SignupView.this.loginViewModel.firePropertyChanged();
                            SignupView.this.viewManagerModel.setActiveView(SignupView.this.loginViewModel.getViewName());
                            SignupView.this.viewManagerModel.firePropertyChanged();
                        }
                    }}
        );
        Signup.addActionListener(e ->
                {
                    if (e.getSource().equals(Signup)) {
                        SignupState currentState = signupViewModel.getState();
                        if(currentState.getUsername().isEmpty() || currentState.getPassword().isEmpty() || currentState.getRepeatPassword().isEmpty())
                        {
                            JOptionPane.showMessageDialog(this,"Please fill in all fields.");
                        }
                        else {
                            signupController.execute(currentState.getUsername(), currentState.getPassword(), currentState.getRepeatPassword());

                        }
                    }
                }
        );
        usernameInputField.addKeyListener(
                new KeyListener() {
                    @Override
                    public void keyTyped(KeyEvent e) {
                        SignupState currentState = SignupView.this.signupViewModel.getState();
                        String text = usernameInputField.getText() + e.getKeyChar();
                        currentState.setUsername(text);
                        SignupView.this.signupViewModel.setState(currentState);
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
                        SignupState currentState = SignupView.this.signupViewModel.getState();
                        currentState.setPassword(passwordInputField.getText() + e.getKeyChar());
                        SignupView.this.signupViewModel.setState(currentState);
                    }

                    @Override
                    public void keyPressed(KeyEvent e) {

                    }

                    @Override
                    public void keyReleased(KeyEvent e) {

                    }
                }
        );

        repeatPasswordInputField.addKeyListener(
                new KeyAdapter() {
                    @Override
                    public void keyReleased(KeyEvent e) {
                        SignupState currentState = SignupView.this.signupViewModel.getState();
                        currentState.setRepeatPassword(new String(repeatPasswordInputField.getPassword()));
                    }
                }
        );

        main.add(title);
        main.add(usernameInput);
        main.add(passwordInput);
        main.add(repeatPasswordInput);
        main.add(buttons);
        this.add(main);
    }


    private void submit() {
        String username = usernameInputField.getText();
        String password = new String(passwordInputField.getPassword());
        String repeatPassword = new String(repeatPasswordInputField.getPassword());
        if (username.isEmpty() || password.isEmpty() || repeatPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }
        signupController.execute(username, password, repeatPassword);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        SignupState state = (SignupState) evt.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private void showState(SignupState state) {
        if (state.getUsernameError() != null) {
            JOptionPane.showMessageDialog(this, state.getUsernameError());
        }
        if (state.getPasswordError() != null) {
            JOptionPane.showMessageDialog(this, state.getPasswordError());
        }
        if (state.getRepeatPasswordError() != null) {
            JOptionPane.showMessageDialog(this, state.getRepeatPasswordError());
        }
        usernameInputField.setText("");
        passwordInputField.setText("");
        repeatPasswordInputField.setText("");
    }
}
