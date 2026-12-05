package view;

import adapters.ViewManagerModel;
import adapters.login.LoginController;
import adapters.login.LoginState;
import adapters.login.LoginViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class LoginView extends JPanel implements PropertyChangeListener {
    private final JTextField usernameInputField = new JTextField(15);
    private final JPasswordField passwordInputField = new JPasswordField(15);
    private final LoginController loginController;
    private final JButton loginButton;
    private final JButton signupButton;

    public LoginView(LoginController controller, LoginViewModel loginViewModel, String signupViewName, ViewManagerModel viewManagerModel) {

        this.setLayout(new GridBagLayout());
        this.loginController = controller;
        loginViewModel.addPropertyChangeListener(this);

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));

        JPanel title = new JPanel();
        title.add(new JLabel(loginViewModel.TITLE_LABEL));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel usernameInput = new JPanel();
        usernameInput.add(new JLabel(loginViewModel.USERNAME_LABEL));
        usernameInput.add(usernameInputField);

        JPanel passwordInput = new JPanel();
        passwordInput.add(new JLabel(loginViewModel.PASSWORD_LABEL));
        passwordInput.add(passwordInputField);

        JPanel buttons = new JPanel();
        loginButton = new JButton(LoginViewModel.Login_BUTTON_LABEL);
        buttons.add(loginButton);
        signupButton = new JButton(LoginViewModel.Signup_BUTTON_LABEL);
        buttons.add(signupButton);
        signupButton.addActionListener(event -> {
            viewManagerModel.setActiveView(signupViewName);
            viewManagerModel.firePropertyChanged();
        });
        loginButton.addActionListener(event -> submit());

        main.add(title);
        main.add(usernameInput);
        main.add(passwordInput);
        main.add(buttons);
        this.add(main);
    }

    private void submit() {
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
