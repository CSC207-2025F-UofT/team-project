package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.signup.SignupViewModelListener;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class SignupView extends JPanel implements SignupViewModelListener {
    private final SignupViewModel viewModel;
    private final SignupController controller;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField repeatField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton signupButton = new JButton("Sign up");
    private final JButton backButton = new JButton("Back to log in");

    public SignupView(SignupViewModel viewModel, SignupController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addListener(this);
        buildLayout();
        wireEvents();
    }

    private void buildLayout() {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);

        JLabel title = new JLabel("Create account");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        add(title, c);

        c.gridwidth = 1;
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 1;
        c.gridx = 0;
        add(new JLabel("Username"), c);
        c.gridx = 1;
        add(usernameField, c);
        c.gridy = 2;
        c.gridx = 0;
        add(new JLabel("Password"), c);
        c.gridx = 1;
        add(passwordField, c);
        c.gridy = 3;
        c.gridx = 0;
        add(new JLabel("Repeat password"), c);
        c.gridx = 1;
        add(repeatField, c);

        errorLabel.setForeground(Color.RED);
        c.gridy = 4;
        c.gridx = 0;
        c.gridwidth = 2;
        add(errorLabel, c);

        JPanel buttons = new JPanel();
        buttons.add(signupButton);
        buttons.add(backButton);
        c.gridy = 5;
        c.anchor = GridBagConstraints.CENTER;
        add(buttons, c);
    }

    private void wireEvents() {
        usernameField.getDocument().addDocumentListener(new SimpleDocumentListener(() ->
                viewModel.getState().setUsername(usernameField.getText())));
        passwordField.getDocument().addDocumentListener(new SimpleDocumentListener(() ->
                viewModel.getState().setPassword(new String(passwordField.getPassword()))));
        repeatField.getDocument().addDocumentListener(new SimpleDocumentListener(() ->
                viewModel.getState().setRepeatPassword(new String(repeatField.getPassword()))));

        signupButton.addActionListener(e -> {
            SignupState s = viewModel.getState();
            controller.execute(s.getUsername(), s.getPassword(), s.getRepeatPassword());
        });
        backButton.addActionListener(e -> controller.switchToLoginView());
    }

    @Override
    public void signupStateChanged(SignupState state) {
        usernameField.setText(state.getUsername());
        passwordField.setText(state.getPassword());
        repeatField.setText(state.getRepeatPassword());
        errorLabel.setText(state.getSignupError() == null ? " " : state.getSignupError());
    }

    private static class SimpleDocumentListener implements DocumentListener {
        private final Runnable onChange;
        SimpleDocumentListener(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            onChange.run();
        }
    }
}