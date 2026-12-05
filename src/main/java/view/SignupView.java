package view;

import adapters.ViewManagerModel;
import adapters.signup.SignupController;
import adapters.signup.SignupState;
import adapters.signup.SignupViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The View for the Signup Use Case.
 */
public class SignupView extends JPanel implements PropertyChangeListener {
    private final JTextField usernameInputField = new JTextField(15);
    private final JPasswordField passwordInputField = new JPasswordField(15);
    private final JPasswordField repeatPasswordInputField = new JPasswordField(15);
    private final SignupController signupController;
    private final JButton signupButton;
    private final JButton loginButton;

    public SignupView(SignupController controller, SignupViewModel signupViewModel, String loginViewName, ViewManagerModel viewManagerModel) {
        this.signupController = controller;
        signupViewModel.addPropertyChangeListener(this);
        this.setLayout(new GridBagLayout());
        JLabel title = new JLabel(SignupViewModel.TITLE_LABEL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));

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
        signupButton = new JButton(SignupViewModel.Signup_BUTTON_LABEL);
        buttons.add(signupButton);
        loginButton = new JButton(SignupViewModel.Login_BUTTON_LABEL);
        buttons.add(loginButton);
        loginButton.addActionListener(event -> {
            viewManagerModel.setActiveView(loginViewName);
            viewManagerModel.firePropertyChanged();
        });
        signupButton.addActionListener(event -> submit());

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
        // Re-enabled in showState, once the use case reports back.
        setButtonsEnabled(false);
        signupController.execute(username, password, repeatPassword);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        SignupState state = (SignupState) evt.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private void setButtonsEnabled(boolean enabled) {
        signupButton.setEnabled(enabled);
        // Switching screens is blocked too, so a result never arrives on the other screen.
        loginButton.setEnabled(enabled);
    }

    private void showState(SignupState state) {
        setButtonsEnabled(true);
        if (state.getUsernameError() != null) {
            JOptionPane.showMessageDialog(this, state.getUsernameError());
        }
        if (state.getPasswordError() != null) {
            JOptionPane.showMessageDialog(this, state.getPasswordError());
        }
        if (state.getRepeatPasswordError() != null) {
            JOptionPane.showMessageDialog(this, state.getRepeatPasswordError());
        }
        passwordInputField.setText("");
        repeatPasswordInputField.setText("");
    }
}
