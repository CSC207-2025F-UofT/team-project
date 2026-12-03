package view;

import interface_adapter.welcome.WelcomeViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Objects;

/** The entry screen. Its buttons navigate without performing business operations. */
public class WelcomeView extends JPanel {
    public WelcomeView(Runnable openSignUp, Runnable openLogin) {
        Objects.requireNonNull(openSignUp, "Sign Up navigation is required.");
        Objects.requireNonNull(openLogin, "Login navigation is required.");

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel(WelcomeViewModel.TITLE_LABEL);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20.0f));
        title.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(16));

        JLabel subtitle = new JLabel("Welcome to Student Task Planner");
        subtitle.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        add(subtitle);
        add(Box.createVerticalStrut(12));

        JButton login = new JButton("Login");
        login.addActionListener(event -> openLogin.run());
        JButton signUp = new JButton("Sign Up");
        signUp.addActionListener(event -> openSignUp.run());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        actions.add(login);
        actions.add(signUp);
        add(actions);
    }
}
