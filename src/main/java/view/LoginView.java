
package view;

import interface_adapter.Login.LoginController;
import interface_adapter.Login.LoginState;
import interface_adapter.Login.LoginViewModel;
import interface_adapter.Login.LoginViewModelListener;
import interface_adapter.Signup.SignupViewModel;
import interface_adapter.ViewManagerModel;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Displays the login form and forwards actions to the login controller.
 */
public class LoginView extends JPanel implements LoginViewModelListener {

    /** The number of columns in the input fields. */
    private static final int FIELD_COLUMNS = 15;

    /** The red component of the background color. */
    private static final int BACKGROUND_RED = 240;

    /** The green component of the background color. */
    private static final int BACKGROUND_GREEN = 249;

    /** The blue component of the background color. */
    private static final int BACKGROUND_BLUE = 250;

    /** The font size of the title. */
    private static final int TITLE_FONT_SIZE = 70;

    /** The horizontal gap between buttons. */
    private static final int BUTTON_HORIZONTAL_GAP = 15;

    /** The vertical gap between buttons. */
    private static final int BUTTON_VERTICAL_GAP = 5;

    /** The vertical space below the title. */
    private static final int TITLE_SPACING = 30;

    /** The vertical space above the error label. */
    private static final int ERROR_SPACING = 10;

    /** The view model for the login form. */
    private final LoginViewModel loginViewModel;

    /** The controller for the Login Use Case. */
    private LoginController loginController;

    /** The input field for the username. */
    private final JTextField usernameField =
            new JTextField(FIELD_COLUMNS);

    /** The input field for the password. */
    private final JPasswordField passwordField =
            new JPasswordField(FIELD_COLUMNS);

    /** The label displaying login errors. */
    private final JLabel errorLabel = new JLabel(" ");

    /**
     * Creates a LoginView with the required dependencies.
     *
     * @param loginModel the view model for the login form
     * @param viewManagerModel the model for application navigation
     */
    public LoginView(final LoginViewModel loginModel,
                     final ViewManagerModel viewManagerModel) {

        this.loginViewModel = loginModel;
        loginModel.addListener(this);

        // Set background.
        setBackground(new Color(BACKGROUND_RED,
                BACKGROUND_GREEN, BACKGROUND_BLUE));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // Title.
        JLabel title = new JLabel("Welcome To Flicksy!");
        title.setFont(new Font("Verdana", Font.BOLD, TITLE_FONT_SIZE));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Input fields.
        LabelTextPanel usernameInfo = new LabelTextPanel(
                new JLabel("Username"), usernameField);

        LabelTextPanel passwordInfo = new LabelTextPanel(
                new JLabel("Password"), passwordField);

        usernameInfo.setOpaque(false);
        passwordInfo.setOpaque(false);

        usernameInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameInfo.setMaximumSize(usernameInfo.getPreferredSize());
        passwordInfo.setMaximumSize(passwordInfo.getPreferredSize());

        // Buttons.
        JPanel buttons = new JPanel(new FlowLayout(
                FlowLayout.CENTER, BUTTON_HORIZONTAL_GAP,
                BUTTON_VERTICAL_GAP));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginButton = new JButton("Login");
        JButton signupButton = new JButton("Sign Up");

        buttons.add(loginButton);
        buttons.add(signupButton);
        buttons.setMaximumSize(buttons.getPreferredSize());

        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Layout.
        add(Box.createVerticalGlue());
        add(title);
        add(Box.createRigidArea(new Dimension(0, TITLE_SPACING)));
        add(usernameInfo);
        add(passwordInfo);
        add(Box.createRigidArea(new Dimension(0, ERROR_SPACING)));
        add(errorLabel);
        add(buttons);
        add(Box.createVerticalGlue());

        // Login button.
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            loginController.execute(username, password);
        });

        // Signup button.
        signupButton.addActionListener(e -> {
            viewManagerModel.setState(SignupViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });
    }

    /**
     * Refreshes the displayed fields from the current view model state.
     */
    @Override
    public void stateChanged() {
        LoginState state = loginViewModel.getState();

        usernameField.setText(state.getUsername());

        String error = state.getLoginError();
        errorLabel.setText(error == null ? " " : error);
    }

    /**
     * Connects the login view to its controller.
     *
     * @param controller the controller used by this view
     */
    public void setLoginController(final LoginController controller) {
        this.loginController = controller;
    }
}
