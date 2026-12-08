package frameworks_and_drivers;

import interface_adapter.reset_password.ResetPasswordController;
import interface_adapter.reset_password.ResetPasswordViewModel;
import interface_adapter.reset_password.ResetPasswordViewModelListener;

import javax.swing.*;
import java.awt.*;

public class ResetPasswordView extends JPanel implements ResetPasswordViewModelListener {

    private final ResetPasswordViewModel resetPasswordViewModel;
    private ResetPasswordController resetPasswordController;

    private final JTextField passwordField = new JTextField();
    private final JPasswordField confirmPasswordField = new JPasswordField();

    private final JButton confirmButton = new JButton("Confirm");

    public ResetPasswordView(ResetPasswordViewModel resetPasswordViewModel) {
        this.resetPasswordViewModel = resetPasswordViewModel;
        this.resetPasswordViewModel.addListener(this);

        final JLabel resetPasswordLabel = new JLabel("Reset Password");
        resetPasswordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        final LabelTextPanel passwordPanel = new LabelTextPanel(new JLabel("Password: "), passwordField);
        final LabelTextPanel confirmPasswordPanel = new LabelTextPanel(new JLabel("Confirm Password: "), confirmPasswordField);

        resetPasswordLabel.setBorder(BorderFactory.createEmptyBorder(150, 0, 75, 0));
        this.add(resetPasswordLabel);
        this.add(passwordPanel);
        this.add(confirmPasswordPanel);
        this.add(Box.createVerticalStrut(75));
        this.add(confirmButton);

        Component[] components = this.getComponents();

        for (int i = 1; i < components.length; i++) {
            components[i].setMaximumSize(components[i].getPreferredSize());
            ((JComponent) components[i]).setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        confirmButton.setPreferredSize(new Dimension(120, 30));
        confirmButton.setMaximumSize(new Dimension(120, 30));
        initializeListeners();
    }

    public void stateChanged(){
        ResetPasswordViewModel.ResetPasswordViewActions action = resetPasswordViewModel.getAction();
        resetPasswordViewModel.setAction(ResetPasswordViewModel.ResetPasswordViewActions.NONE);

        switch(action){
            case CLEAR_FIELDS:
                clearFields();
                break;
            case MESSAGE:
                JOptionPane.showMessageDialog(this, resetPasswordViewModel.getMessage());
                break;
            case NONE:
                break;
        }
    }

    public void setResetPasswordController(ResetPasswordController resetPasswordController) {
        this.resetPasswordController = resetPasswordController;
    }

    private void initializeListeners(){
        confirmButton.addActionListener(e -> {
            resetPasswordController.execute(passwordField.getText(), confirmPasswordField.getPassword());
        });
    }

    private void clearFields(){
        passwordField.setText("");
        confirmPasswordField.setText("");
    }
}
