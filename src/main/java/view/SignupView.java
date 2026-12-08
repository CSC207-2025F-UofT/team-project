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
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupViewModel;

/**
 * Where a new player makes an account: a username and the password
 * typed twice. After signing up they are sent back to the login screen.
 */
public class SignupView extends JPanel implements PropertyChangeListener {

    private final SignupViewModel signupViewModel;
    private ViewManagerModel viewManagerModel;
    private SignupController signupController;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField repeatPasswordField = new JPasswordField(20);
    private final JLabel errorLabel = Theme.errorLabel();

    public SignupView(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
        this.signupViewModel.addPropertyChangeListener(this);

        // A GridBagLayout with one thing in it keeps that thing in the middle.
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);

        JLabel title = Theme.title("UofTears");
        JLabel subtitle = Theme.note("Make an account to start your week");
        title.setAlignmentX(CENTER_ALIGNMENT);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        Theme.styleField(usernameField);
        Theme.styleField(passwordField);
        Theme.styleField(repeatPasswordField);

        JButton signupButton = Theme.primaryButton("Sign Up");
        JButton backButton = Theme.button("Back to Login");

        // Labels above their boxes, and the two buttons at the bottom.
        JPanel form = Theme.card();
        form.setLayout(new GridLayout(0, 1, 0, 6));
        form.add(Theme.label("Username"));
        form.add(usernameField);
        form.add(Theme.label("Password"));
        form.add(passwordField);
        form.add(Theme.label("Repeat password"));
        form.add(repeatPasswordField);
        form.add(errorLabel);
        form.add(signupButton);
        form.add(backButton);
        form.setMaximumSize(new Dimension(360, form.getPreferredSize().height));

        JPanel column = Theme.clearPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(title);
        column.add(Box.createVerticalStrut(4));
        column.add(subtitle);
        column.add(Box.createVerticalStrut(24));
        column.add(form);
        add(column);

        ActionListener signup = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (signupController != null) {
                    signupController.execute(usernameField.getText(),
                            new String(passwordField.getPassword()),
                            new String(repeatPasswordField.getPassword()));
                }
            }
        };
        signupButton.addActionListener(signup);
        // Pressing Enter in the last box signs up too.
        repeatPasswordField.addActionListener(signup);

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (viewManagerModel != null) {
                    viewManagerModel.show(LoginViewModel.VIEW_NAME);
                }
            }
        });
    }

    public String getViewName() {
        return signupViewModel.getViewName();
    }

    public void setSignupController(SignupController signupController) {
        this.signupController = signupController;
    }

    public void setViewManagerModel(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        String error = signupViewModel.getState().getErrorMessage();
        errorLabel.setText(error.isEmpty() ? " " : error);
    }
}
