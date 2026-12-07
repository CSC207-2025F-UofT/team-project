package frameworks.view;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import interface_adapter.adopter_login.AdopterLoginController;
import interface_adapter.adopter_login.AdopterLoginState;
import interface_adapter.adopter_login.AdopterLoginViewModel;
import interface_adapter.adopter_signup.AdopterSignupViewModel;
import interface_adapter.navigation.NavigationController;
import interface_adapter.role_select.RoleSelectViewModel;

/**
 * Adopter login screen: username + password, with a link to sign up.
 */
public class AdopterLoginView extends JPanel implements PropertyChangeListener {
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JLabel messageLabel = FormUtils.authMessageLabel();

    public AdopterLoginView(AdopterLoginViewModel viewModel,
                            AdopterLoginController controller,
                            NavigationController navigationController) {
        setLayout(new BorderLayout());
        setName(AdopterLoginViewModel.VIEW_NAME);
        viewModel.addPropertyChangeListener(this);

        final JButton loginButton = FormUtils.primaryButton("Log in");
        final JButton signupLink = FormUtils.linkButton("Need an account? Sign up");
        final JButton backButton = FormUtils.secondaryButton("Back");

        loginButton.addActionListener(e ->
                controller.execute(usernameField.getText(), new String(passwordField.getPassword())));
        // Pressing Enter in the password box also logs in.
        passwordField.addActionListener(e -> loginButton.doClick());
        signupLink.addActionListener(e -> {
            clearForm();
            navigationController.goTo(AdopterSignupViewModel.VIEW_NAME);
        });
        backButton.addActionListener(e -> {
            clearForm();
            navigationController.goTo(RoleSelectViewModel.VIEW_NAME);
        });

        final JPanel form = FormUtils.authForm();
        form.add(FormUtils.authTitle("Adopter Login"));
        form.add(FormUtils.gap(6));
        form.add(FormUtils.authSubtitle("Welcome back! Log in to continue"));
        form.add(FormUtils.gap(24));
        form.add(FormUtils.authField("Username", usernameField));
        form.add(FormUtils.gap(14));
        form.add(FormUtils.authField("Password", passwordField));
        form.add(FormUtils.gap(10));
        form.add(messageLabel);
        form.add(FormUtils.gap(10));
        form.add(loginButton);
        form.add(FormUtils.gap(8));
        form.add(signupLink);
        form.add(FormUtils.gap(4));
        form.add(backButton);
        add(FormUtils.centerOnPage(form), BorderLayout.CENTER);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final AdopterLoginState state = (AdopterLoginState) evt.getNewValue();
        if (state.getError() == null) {
            // After signup (username pre-filled) or after a successful login (cleared).
            usernameField.setText(state.getUsername());
        }
        // On an error, keep what the user typed in the username box.
        passwordField.setText("");
        FormUtils.showMessage(messageLabel, state.getError(), state.getNotice());
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        messageLabel.setText(" ");
    }
}
