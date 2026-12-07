package views;

import interface_adapter.ViewManagerModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;

import javax.swing.*;

import interface_adapter.signup.SignupViewModelListener;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SignupView extends JPanel implements SignupViewModelListener {
    private final SignupViewModel signupViewModel;
    private final ViewManagerModel viewManagerModel;

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    private final JLabel errorField = new JLabel();

    private SignupController signupController;

    public SignupView(SignupViewModel signupViewModel,
                      ViewManagerModel viewManagerModel) {
        this.signupViewModel = signupViewModel;
        this.viewManagerModel = viewManagerModel;
        this.signupViewModel.addListener(this);

        JPanel usernamePanel = new JPanel();
        JPanel passwordPanel = new JPanel();
        JPanel buttonPanel = new JPanel();

        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.Y_AXIS));
        usernamePanel.add(new JLabel("Username"));
        usernamePanel.add(usernameField);
        usernamePanel.setMaximumSize(usernamePanel.getPreferredSize());
        usernamePanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        passwordField.setEchoChar('*');

        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.Y_AXIS));
        passwordPanel.add(new JLabel("Password"));
        passwordPanel.add(passwordField);
        passwordPanel.setMaximumSize(passwordPanel.getPreferredSize());
        errorField.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        passwordPanel.add(errorField);
        passwordPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        final JButton signup = new JButton("Sign Up");
        final JButton login = new JButton("Back to Login");

        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.add(login);
        buttonPanel.add(signup);
        buttonPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(Box.createVerticalStrut(100));
        this.add(usernamePanel);
        this.add(Box.createVerticalStrut(20));
        this.add(passwordPanel);
        this.add(Box.createVerticalStrut(10));
        this.add(errorField);
        this.add(Box.createVerticalStrut(20));
        this.add(buttonPanel);

        signup.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final SignupState state = signupViewModel.getState();
                String password = new String(passwordField.getPassword());

                state.setUsername(usernameField.getText());
                state.setPassword(password);

                signupViewModel.setState(state);

                signupController.execute(state.getUsername(), state.getPassword());
            }
        });

        login.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clear();
                viewManagerModel.setState("login");
                viewManagerModel.notifyViewChanged();
            }
        });

    }

    private void clear() {
        signupViewModel.setState(new SignupState());
        signupViewModel.notifyStateChanged();
    }

    public void stateChanged() {
        final SignupState state = signupViewModel.getState();
        usernameField.setText(state.getUsername());
        passwordField.setText(state.getPassword());
        errorField.setText(state.getErrorMessage());
    }

    public void setSignupController(SignupController signupController) {
        this.signupController = signupController;
    }

}
