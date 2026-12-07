
package view;

import interface_adapter.Signup.SignupController;
import interface_adapter.Signup.SignupState;
import interface_adapter.Signup.SignupViewModel;
import interface_adapter.Signup.SignupViewModelListener;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Displays the signup form and forwards actions to the signup controller.
 */
public class SignupView extends JPanel
        implements SignupViewModelListener {

    /** The number of columns in the input fields. */
    private static final int FIELD_COLUMNS = 15;

    /** The number of columns in the signup form. */
    private static final int FORM_COLUMNS = 2;

    /** The horizontal gap between form components. */
    private static final int HORIZONTAL_GAP = 10;

    /** The vertical gap between form components. */
    private static final int VERTICAL_GAP = 10;

    /** The view model for the signup form. */
    private final SignupViewModel signupViewModel;

    /** The controller for the Signup Use Case. */
    private SignupController signupController;

    /** The input field for the username. */
    private final JTextField usernameField =
            new JTextField(FIELD_COLUMNS);

    /** The input field for the password. */
    private final JPasswordField passwordField =
            new JPasswordField(FIELD_COLUMNS);

    /** The input field for password confirmation. */
    private final JPasswordField repeatPasswordField =
            new JPasswordField(FIELD_COLUMNS);

    /** The label displaying signup errors. */
    private final JLabel errorLabel = new JLabel(" ");

    /**
     * Creates a SignupView with the required dependencies.
     *
     * @param signupModel the view model for the signup form
     */
    public SignupView(final SignupViewModel signupModel) {

        this.signupViewModel = signupModel;
        signupModel.addListener(this);

        JLabel title = new JLabel("Create Flicksy Account");

        JButton signupButton = new JButton("Sign Up");
        JButton loginButton = new JButton("Back to Login");

        JPanel form = new JPanel(new GridLayout(
                0, FORM_COLUMNS, HORIZONTAL_GAP, VERTICAL_GAP));

        form.add(new JLabel("Username:"));
        form.add(usernameField);

        form.add(new JLabel("Password:"));
        form.add(passwordField);

        form.add(new JLabel("Confirm Password:"));
        form.add(repeatPasswordField);

        errorLabel.setForeground(Color.RED);

        this.setLayout(new FlowLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(title);
        content.add(form);
        content.add(errorLabel);
        content.add(signupButton);
        content.add(loginButton);

        this.add(content);

        // Create account.
        signupButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String repeatPassword =
                    new String(repeatPasswordField.getPassword());

            signupController.execute(
                    username, password, repeatPassword);
        });

        // Back to Login.
        loginButton.addActionListener(e ->
                signupController.switchToLoginView());
    }

    /**
     * Connects the signup view to its controller.
     *
     * @param controller the controller for signup actions
     */
    public void setSignupController(final SignupController controller) {
        this.signupController = controller;
    }

    /**
     * Refreshes the displayed fields from the current view model state.
     */
    @Override
    public void stateChanged() {
        SignupState state = signupViewModel.getState();

        String error = state.getUsernameError();
        errorLabel.setText(error == null ? " " : error);
    }
}
