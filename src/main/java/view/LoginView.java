package view;

import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupViewModel;

/**
 * The first screen: log in with a username and password, or go to the
 * sign-up screen to make an account.
 */
public class LoginView extends JPanel implements PropertyChangeListener {

    private final LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private LoginController loginController;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel errorLabel = Theme.errorLabel();

    public LoginView(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
        this.loginViewModel.addPropertyChangeListener(this);

        // A GridBagLayout with one thing in it keeps that thing in the middle.
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);

        JLabel title = Theme.title("UofTears");
        JLabel subtitle = Theme.note("Log in to survive the semester");
        title.setAlignmentX(CENTER_ALIGNMENT);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        Theme.styleField(usernameField);
        Theme.styleField(passwordField);

        JButton loginButton = Theme.primaryButton("Login");
        JButton signupButton = Theme.button("Sign Up");

        // Labels above their boxes, and the two buttons at the bottom.
        JPanel form = Theme.card();
        form.setLayout(new GridLayout(0, 1, 0, 6));
        form.add(Theme.label("Username"));
        form.add(usernameField);
        form.add(Theme.label("Password"));
        form.add(passwordField);
        form.add(errorLabel);
        form.add(loginButton);
        form.add(signupButton);
        form.setMaximumSize(new Dimension(360, form.getPreferredSize().height));

        JPanel column = Theme.clearPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(title);
        column.add(Box.createVerticalStrut(4));
        column.add(subtitle);
        column.add(Box.createVerticalStrut(24));
        column.add(form);
        add(column);

        ActionListener login = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (loginController != null) {
                    loginController.execute(usernameField.getText(),
                            new String(passwordField.getPassword()));
                }
            }
        };
        loginButton.addActionListener(login);
        // Pressing Enter in the password box logs in too.
        passwordField.addActionListener(login);

        signupButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (viewManagerModel != null) {
                    viewManagerModel.show(SignupViewModel.VIEW_NAME);
                }
            }
        });
    }

    public String getViewName() {
        return loginViewModel.getViewName();
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }

    public void setViewManagerModel(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    /** Empties the boxes, so the next person does not see the last login. */
    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        String error = loginViewModel.getState().getErrorMessage();
        errorLabel.setText(error.isEmpty() ? " " : error);
    }
}
