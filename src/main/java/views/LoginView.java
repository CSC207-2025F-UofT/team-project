package views;

import entity.User;
import use_case.login.LoginInteractor;
import use_case.signup.SignupInteractor;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/** The sign-up / log-in screen. When someone gets in, it hands their User to onLoggedIn. */
public class LoginView extends JPanel {
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    private final SignupInteractor signupInteractor;
    private final LoginInteractor loginInteractor;
    private final Consumer<User> onLoggedIn;

    public LoginView(SignupInteractor signupInteractor, LoginInteractor loginInteractor, Consumer<User> onLoggedIn) {
        super(new BorderLayout(10, 10));
        this.signupInteractor = signupInteractor;
        this.loginInteractor = loginInteractor;
        this.onLoggedIn = onLoggedIn;
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Welcome, walker!", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        add(form, BorderLayout.CENTER);

        JButton signUpButton = new JButton("Sign up");
        JButton logInButton = new JButton("Log in");
        signUpButton.addActionListener(e -> signUp());
        logInButton.addActionListener(e -> logIn());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(signUpButton);
        buttons.add(logInButton);
        add(buttons, BorderLayout.SOUTH);
    }

    private void signUp() {
        try {
            User user = signupInteractor.execute(usernameField.getText(), password());
            JOptionPane.showMessageDialog(this, "Account created. Welcome, " + user.username() + "!");
            onLoggedIn.accept(user);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showUnexpectedError(e);
        }
    }

    private void logIn() {
        try {
            onLoggedIn.accept(loginInteractor.execute(usernameField.getText(), password()));
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showUnexpectedError(e);
        }
    }

    private String password() {
        return new String(passwordField.getPassword());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Oops", JOptionPane.ERROR_MESSAGE);
    }

    /** Something we didn't expect (e.g. the database refused the request): show it instead of failing silently. */
    private void showUnexpectedError(RuntimeException e) {
        e.printStackTrace(); // full details in the IntelliJ Run console
        showError("Something went wrong talking to the database:\n" + e.getMessage());
    }
}
