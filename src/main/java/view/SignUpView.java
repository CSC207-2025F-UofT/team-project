package view;

import interface_adapter.SignUp.SignUpController;
import interface_adapter.SignUp.SignUpState;
import interface_adapter.SignUp.SignUpViewModel;
import interface_adapter.ViewNames;
import interface_adapter.ViewNames;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;

public class SignUpView extends JPanel implements PropertyChangeListener {
    private final SignUpViewModel signUpViewModel;
    private SignUpController signUpController;

    private final JTextField nameField = new JTextField(20);
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JTextField zipCodeField = new JTextField(20);
    private final JTextField countryCodeField = new JTextField(20);

    private final JButton signUpButton = new JButton("Sign Up");
    private final JLabel messageLabel = new JLabel("");

    public SignUpView(SignUpViewModel signUpViewModel){
        this.signUpViewModel = signUpViewModel;
        this.signUpViewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(40));
        add(title);
        add(Box.createVerticalStrut(30));

        add(createField("Name", nameField));
        add(createField("Username", usernameField));
        add(createField("Password", passwordField));
        add(createField("Zip / Postal Code", zipCodeField));
        add(createField("Country Code", countryCodeField));

        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(20));
        add(signUpButton);
        add(Box.createVerticalStrut(10));
        add(messageLabel);

        signUpButton.addActionListener((e -> submit()));
    }

    private JPanel createField(String label, JTextField field){
        JPanel panel = new JPanel(new FlowLayout());
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setPreferredSize(new Dimension(140, 25));

        panel.add(fieldLabel);
        panel.add(field);

        panel.setMaximumSize(new Dimension(420, 45));

        return panel;
    }

    private void submit() {
        char[] password = passwordField.getPassword();

        try {
            signUpController.execute(
                    usernameField.getText(),
                    new String(password),
                    nameField.getText(),
                    zipCodeField.getText(),
                    countryCodeField.getText()
            );
        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    public void setSignUpController(SignUpController controller){
        this.signUpController = controller;
    }

    public String getViewName() {
        return interface_adapter.ViewNames.SIGN_UP;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event){
        SignUpState state = signUpViewModel.getState();

        if (state.isSuccess()) {
            messageLabel.setForeground(new Color(0, 128, 0));
            messageLabel.setText("Account created successfully!");
        } else {
            messageLabel.setForeground((Color.RED));
            messageLabel.setText(state.getErrorMessage());
        }
    }
}
