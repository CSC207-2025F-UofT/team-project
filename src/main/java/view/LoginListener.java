package view;
import interface_adapter.login.LoginViewModel;
import javax.swing.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
public class LoginListener implements PropertyChangeListener{
    private final LoginView view;
    private final LoginViewModel model;
    private final JPasswordField password;

    public LoginListener(LoginView view, LoginViewModel model,
                         JPasswordField password) {
        this.view = view;
        this.model = model;
        this.password = password;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!"result".equals(event.getPropertyName())) {
            return;
        }

        // Display the result of the completed attempt.
        password.setText("");
        JOptionPane.showMessageDialog(view, model.getMessage());

        if (model.isSuccessful()) {
            view.dispose();
        }
    }
}
