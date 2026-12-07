package view;
import interface_adapter.signup.SignUpViewModel;
import javax.swing.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
public class SignUpListener implements PropertyChangeListener{
    private final SignUpView view;
    private final SignUpViewModel model;

    public SignUpListener(SignUpView view, SignUpViewModel model) {
        this.view = view;
        this.model = model;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!"result".equals(event.getPropertyName())) {
            return;
        }

        // Display the signup result.
        JOptionPane.showMessageDialog(view, model.getMessage());

        if (model.isSuccessful()) {
            view.dispose();
        }
    }
}
