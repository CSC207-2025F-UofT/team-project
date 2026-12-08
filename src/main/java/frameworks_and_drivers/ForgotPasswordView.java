package frameworks_and_drivers;

import interface_adapter.forgot_password.ForgotPasswordController;
import interface_adapter.forgot_password.ForgotPasswordViewModel;
import interface_adapter.forgot_password.ForgotPasswordViewModelListener;
import interface_adapter.login.LoginState;
import use_case.forgot_password.ForgotPasswordInputBoundary;

import javax.swing.*;
import java.awt.*;

public class ForgotPasswordView extends JPanel implements ForgotPasswordViewModelListener {
    private final ForgotPasswordViewModel forgotPasswordViewModel;
    private ForgotPasswordController forgotPasswordController = null;

    private final JButton cancelButton = new JButton("Cancel");
    private final JButton continueButton = new JButton("Continue");

    private final JTextField usernameOrEmailField = new JTextField();

    public ForgotPasswordView(ForgotPasswordViewModel forgotpasswordViewModel) {
        this.forgotPasswordViewModel = forgotpasswordViewModel;
        forgotpasswordViewModel.addListener(this);

        final JLabel title = new JLabel("Forgot Password");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(150, 0, 75, 0));
        this.add(title);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        final JLabel forgotPasswordLabel = new JLabel("Please enter the email address or username associated with " +
                "your account");
        forgotPasswordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotPasswordLabel.setBorder(BorderFactory.createEmptyBorder(75, 0, 75, 0));
        this.add(forgotPasswordLabel);

        LabelTextPanel usernameOrEmailPanel = new LabelTextPanel(new JLabel("Username/Email: "), usernameOrEmailField);
        this.add(usernameOrEmailPanel);

        this.add(Box.createVerticalStrut(75));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(continueButton);
        buttonPanel.add(cancelButton);

        this.add(buttonPanel);

        Component[] components = this.getComponents();

        for (int i = 1; i < components.length; i++) {
            if (!(components[i] instanceof JLabel)) {
                components[i].setMaximumSize(components[i].getPreferredSize());
            }
            ((JComponent) components[i]).setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        initializeListeners();
    }

    public void setForgotPasswordController(ForgotPasswordController forgotPasswordController){
        this.forgotPasswordController = forgotPasswordController;
    }

    @Override
    public void stateChanged() {
        ForgotPasswordViewModel.ForgotPasswordViewActions action = forgotPasswordViewModel.getAction();
        forgotPasswordViewModel.setAction(ForgotPasswordViewModel.ForgotPasswordViewActions.NONE);

        switch (action){
            case CLEAR_FIELDS:
                clearFields();
                break;
            case MESSAGE:
                JOptionPane.showMessageDialog(this, forgotPasswordViewModel.getErrorMessage());
                break;
            case NONE:
                break;
        }
    }

    private void clearFields(){
        usernameOrEmailField.setText("");
    }

    private void initializeListeners(){
        continueButton.addActionListener(e -> {
            forgotPasswordController.execute(usernameOrEmailField.getText());
        });

        cancelButton.addActionListener(e -> {
            forgotPasswordController.switchToLoginView();
        });
    }
}
