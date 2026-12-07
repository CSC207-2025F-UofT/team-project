package view;

import adapters.ViewManagerModel;
import adapters.signup.SignupController;
import adapters.signup.SignupState;
import adapters.signup.SignupViewModel;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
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

    public SignupView(SignupController controller, SignupViewModel signupViewModel,
                      String loginViewName, ViewManagerModel viewManagerModel) {
        this.signupController = controller;
        signupViewModel.addPropertyChangeListener(this);

        signupButton = new JButton(SignupViewModel.SIGNUP_BUTTON_LABEL);
        loginButton = new JButton(SignupViewModel.LOGIN_BUTTON_LABEL);
        loginButton.addActionListener(event -> {
            viewManagerModel.setActiveView(loginViewName);
            viewManagerModel.firePropertyChanged();
        });
        signupButton.addActionListener(event -> submit());
        repeatPasswordInputField.addActionListener(event -> submit());

        AuthForm form = new AuthForm(SignupViewModel.TITLE_LABEL,
                "Create an account to save items and build collections.");
        form.addField(SignupViewModel.USERNAME_LABEL, usernameInputField);
        form.addField(SignupViewModel.PASSWORD_LABEL, passwordInputField);
        form.addField(SignupViewModel.REPEAT_PASSWORD_LABEL, repeatPasswordInputField);
        form.addActions(signupButton, "Already have an account?", loginButton);
        form.installIn(this);
    }

    private void submit() {
        if (!signupButton.isEnabled()) {
            return;   // a request is already running
        }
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
