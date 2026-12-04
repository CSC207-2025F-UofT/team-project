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
import java.util.Objects;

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

    private final Color darkest = Color.decode("#d45776");
    private final Color lightest = Color.decode("#fffcfd");

    public SignUpView(SignUpViewModel signUpViewModel){
        this.signUpViewModel = signUpViewModel;
        this.signUpViewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        signUpButton.setForeground(darkest);

        JLabel title = new JLabel("Create Account");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("Apple Chancery", Font.BOLD, 30));
        title.setForeground(darkest);

        add(Box.createVerticalStrut(45));
        add(title);
        add(Box.createVerticalStrut(25));

        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.add(Box.createVerticalStrut(20));
        main.add(createField("Name", nameField));
        main.add(Box.createVerticalStrut(5));
        main.add(createField("Username", usernameField));
        main.add(Box.createVerticalStrut(5));
        main.add(createField("Password", passwordField));
        main.add(Box.createVerticalStrut(5));
        main.add(createField("Zip / Postal Code", zipCodeField));
        main.add(Box.createVerticalStrut(5));
        main.add(createField("Country Code", countryCodeField));
        main.add(Box.createVerticalStrut(10));
        main.add(signUpButton);
        main.add(messageLabel);
        main.add(Box.createVerticalStrut(25));
        main.setBackground(lightest);
        main.setMaximumSize(new java.awt.Dimension(
                425, main.getPreferredSize().height));
        main.setBorder(BorderFactory.createLineBorder(darkest, 3, true));
        add(main);



        signUpButton.addActionListener((e -> submit()));
    }

    private JPanel createField(String label, JTextField field){
        JPanel panel = new JPanel(new FlowLayout());
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setPreferredSize(new Dimension(140, 25));

        panel.add(fieldLabel);
        panel.add(field);

        fieldLabel.setForeground(darkest);
        panel.setMaximumSize(new Dimension(420, 45));
        panel.setBackground(lightest);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));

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

    private final Image background = new ImageIcon(
            Objects.requireNonNull(getClass().getResource("/background.JPEG"))
    ).getImage();

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
    }
}
