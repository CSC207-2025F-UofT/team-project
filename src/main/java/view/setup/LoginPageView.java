package view.setup;

import interface_adapter.log_in.LoginController;
import interface_adapter.log_in.LoginState;
import interface_adapter.log_in.LoginViewModel;
import java.awt.Graphics;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import view.homepage.HomePageStyle;

/** The first page of the app: "welcome!", a username box, a password box and a Log in button. */
public class LoginPageView extends JPanel implements PropertyChangeListener {
    private static final int FORM_X = 70;
    private static final int FORM_WIDTH = HomePageStyle.WIDTH - 2 * FORM_X;

    private final LoginViewModel viewModel;
    private final LoginController controller;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel messageLabel = SetupStyle.messageLabel();
    private Runnable onGoToSignUp = () -> { };

    public LoginPageView(LoginViewModel viewModel, LoginController controller) {
        super(null);
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        JLabel welcome = HomePageStyle.label("welcome !", HomePageStyle.HANDWRITING.deriveFont(44f));
        welcome.setBounds(0, 250, HomePageStyle.WIDTH, 60);
        add(welcome);

        JLabel usernameCaption = SetupStyle.caption("username");
        usernameCaption.setBounds(FORM_X, 345, FORM_WIDTH, 18);
        add(usernameCaption);
        SetupStyle.underline(usernameField);
        usernameField.setBounds(FORM_X, 363, FORM_WIDTH, 32);
        add(usernameField);

        JLabel passwordCaption = SetupStyle.caption("password");
        passwordCaption.setBounds(FORM_X, 415, FORM_WIDTH, 18);
        add(passwordCaption);
        SetupStyle.underline(passwordField);
        passwordField.setBounds(FORM_X, 433, FORM_WIDTH, 32);
        add(passwordField);

        messageLabel.setBounds(0, 480, HomePageStyle.WIDTH, 20);
        add(messageLabel);

        JButton logInButton = HomePageStyle.roundedButton("Log in", SetupStyle.BUTTON, this::logIn);
        logInButton.setFont(HomePageStyle.UI_FONT.deriveFont(14f));
        logInButton.setBounds((HomePageStyle.WIDTH - 160) / 2, 520, 160, 38);
        add(logInButton);

        JButton signUpLink = SetupStyle.link("Don't have an account? Sign up", () -> onGoToSignUp.run());
        signUpLink.setBounds(0, 570, HomePageStyle.WIDTH, 24);
        add(signUpLink);

        // Pressing Enter in either box also logs in.
        usernameField.addActionListener(event -> logIn());
        passwordField.addActionListener(event -> logIn());
    }

    /** Sets what happens when the user clicks "Sign up" (AppBuilder switches the page). */
    public void setOnGoToSignUp(Runnable onGoToSignUp) {
        this.onGoToSignUp = onGoToSignUp;
    }

    private void logIn() {
        controller.execute(usernameField.getText(), new String(passwordField.getPassword()));
    }

    /** Updates the page whenever the presenter changes the state. */
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        LoginState state = viewModel.getState();
        usernameField.setText(state.getUsername());
        passwordField.setText("");
        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(SetupStyle.ERROR);
            messageLabel.setText(state.getErrorMessage());
        } else if (state.getInfoMessage() != null) {
            messageLabel.setForeground(HomePageStyle.PENCIL_GREEN);
            messageLabel.setText(state.getInfoMessage());
        } else {
            messageLabel.setText(" ");
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        SetupStyle.paintBackground(graphics, getWidth(), getHeight());
    }
}