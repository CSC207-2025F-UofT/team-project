package view;

import adapters.ViewManagerModel;
import adapters.login.LoginController;
import adapters.login.LoginState;
import adapters.login.LoginViewModel;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/** The log-in screen. */
public class LoginView extends JPanel implements PropertyChangeListener {
    private final JTextField usernameInputField = new JTextField(15);
    private final JPasswordField passwordInputField = new JPasswordField(15);
    private final LoginController loginController;
    private final JButton loginButton;
    private final JButton signupButton;

    public LoginView(LoginController controller, LoginViewModel loginViewModel,
                     String signupViewName, ViewManagerModel viewManagerModel) {

        this.loginController = controller;
        loginViewModel.addPropertyChangeListener(this);

        loginButton = new JButton(LoginViewModel.LOGIN_BUTTON_LABEL);
        signupButton = new JButton(LoginViewModel.SIGNUP_BUTTON_LABEL);
        signupButton.addActionListener(event -> {
            viewManagerModel.setActiveView(signupViewName);
            viewManagerModel.firePropertyChanged();
        });
        loginButton.addActionListener(event -> submit());
        // Enter in either field logs in.
        usernameInputField.addActionListener(event -> submit());
        passwordInputField.addActionListener(event -> submit());

        AuthForm form = new AuthForm(LoginViewModel.TITLE_LABEL,
                "Welcome back. Log in to see your collections.");
        form.addField(LoginViewModel.USERNAME_LABEL, usernameInputField);
        form.addField(LoginViewModel.PASSWORD_LABEL, passwordInputField);
        form.addActions(loginButton, "New here?", signupButton);
        form.installIn(this);
    }

    private void submit() {
        if (!loginButton.isEnabled()) {
            return;   // a request is already running
        }
        String username = usernameInputField.getText();
        String password = new String(passwordInputField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }
        // Re-enabled in showState, once the use case reports back.
        setButtonsEnabled(false);
        loginController.execute(username, password);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        LoginState state = (LoginState) evt.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private void setButtonsEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        // Switching screens is blocked too, so a result never arrives on the other screen.
        signupButton.setEnabled(enabled);
    }

    private void showState(LoginState state) {
        setButtonsEnabled(true);
        if (state.getUsernameError() != null) {
            JOptionPane.showMessageDialog(this, state.getUsernameError());
        }
        passwordInputField.setText("");
    }

}
