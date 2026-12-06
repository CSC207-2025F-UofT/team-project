package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.signup.SignupViewModelListener;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Account creation form, based on the course's signup View/Controller pattern.
 */
public class SignupView extends JPanel implements SignupViewModelListener {
    private final SignupViewModel model;
    private final JTextField username = new JTextField(24);
    private final JPasswordField password = new JPasswordField(24);
    private final JPasswordField repeated = new JPasswordField(24);
    private final JLabel error = new JLabel(" ");
    private final JButton signup = new JButton("Create account");
    private final JButton login = new JButton("Back to login");
    private SignupController controller;

    public SignupView(SignupViewModel model) {
        this.model = model;
        model.addListener(this);
        setLayout(new BorderLayout());
        JPanel form =
                AccountViewSupport.form("Create your account", "Choose a username and a password of 8–128 characters.");
        AccountViewSupport.field(form, "Username", username, "signup.username");
        AccountViewSupport.field(form, "Password", password, "signup.password");
        AccountViewSupport.field(form, "Confirm password", repeated, "signup.repeat");
        AccountViewSupport.footer(form, error, signup, login);
        add(form);
        signup.setName("signup.submit");
        login.setName("signup.login");
        signup.addActionListener(event -> {
            SignupState state = model.getState();
            state.setUsername(username.getText());
            state.setPassword(new String(password.getPassword()));
            state.setRepeatPassword(new String(repeated.getPassword()));
            String name = state.getUsername();
            String secret = state.getPassword();
            String confirmation = state.getRepeatPassword();
            AccountViewSupport.run(error, () -> controller.execute(name, secret, confirmation),
                    username, password, repeated, signup, login);
        });
        login.addActionListener(event -> controller.switchToLoginView());
    }

    public void setSignupController(SignupController controller) {
        this.controller = controller;
    }

    @Override
    public void stateChanged() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        SignupState state = model.getState();
        username.setText(state.getUsername());
        password.setText(state.getPassword());
        repeated.setText(state.getRepeatPassword());
        AccountViewSupport.showError(error, state.getUsernameError());
    }
}
