package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Login form; the controller owns the action and the ViewModel owns its result.
 */
public class LoginView extends JPanel implements LoginViewModelListener {
    private final LoginViewModel model;
    private final JTextField username = new JTextField(24);
    private final JPasswordField password = new JPasswordField(24);
    private final JLabel error = new JLabel(" ");
    private final JButton login = new JButton("Log in");
    private final JButton signup = new JButton("Create an account");
    private LoginController controller;

    public LoginView(LoginViewModel model, Runnable openSignup) {
        this.model = model;
        model.addListener(this);
        setLayout(new BorderLayout());
        JPanel form = AccountViewSupport.form("Welcome back", "Sign in to your research workspace.");
        AccountViewSupport.field(form, "Username", username, "login.username");
        AccountViewSupport.field(form, "Password", password, "login.password");
        AccountViewSupport.footer(form, error, login, signup);
        add(form);
        login.setName("login.submit");
        signup.setName("login.signup");
        login.addActionListener(event -> {
            LoginState state = model.getState();
            state.setUsername(username.getText());
            state.setPassword(new String(password.getPassword()));
            String name = state.getUsername();
            String secret = state.getPassword();
            AccountViewSupport.run(error, () -> controller.execute(name, secret),
                    username, password, login, signup);
        });
        password.addActionListener(event -> {
            if (login.isEnabled()) {
                login.doClick();
            }
        });
        signup.addActionListener(event -> openSignup.run());
    }

    public void setLoginController(LoginController controller) {
        this.controller = controller;
    }

    @Override
    public void stateChanged() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        LoginState state = model.getState();
        username.setText(state.getUsername());
        password.setText(state.getPassword());
        AccountViewSupport.showError(error, state.getLoginError());
    }
}
