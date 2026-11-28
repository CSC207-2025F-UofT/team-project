package view;

import interface_adapter.account_settings.AccountSettingsState;
import interface_adapter.account_settings.AccountSettingsViewModel;
import interface_adapter.account_settings.AccountSettingsViewModelListener;
import interface_adapter.account_settings.ChangePasswordController;

import javax.swing.*;
import java.awt.*;

/*
 * The change password controls are based on LoggedInView in the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: moved to their own Account Settings screen; asks for the current
 * password and the new password twice; results shown as popups.
 */

/**
 * The Account Settings screen, reached from the Profile screen.
 * Change username and delete account will be added here.
 */
public class AccountSettingsView extends JPanel implements AccountSettingsViewModelListener {

    private final AccountSettingsViewModel accountSettingsViewModel;

    private final JPasswordField currentPasswordField = new JPasswordField(15);
    private final JPasswordField newPasswordField = new JPasswordField(15);
    private final JPasswordField repeatNewPasswordField = new JPasswordField(15);

    private final JButton changePassword = new JButton("Change Password");
    private final JButton back = new JButton("Back");

    private ChangePasswordController changePasswordController;

    public AccountSettingsView(AccountSettingsViewModel accountSettingsViewModel) {
        this.accountSettingsViewModel = accountSettingsViewModel;
        this.accountSettingsViewModel.addListener(this);

        final JLabel title = new JLabel("Account Settings");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final FormPanel form = new FormPanel();
        form.addRow("Current Password", currentPasswordField);
        form.addRow("New Password", newPasswordField);
        form.addRow("Confirm Password", repeatNewPasswordField);

        final JPanel buttons = new JPanel();
        buttons.add(changePassword);
        buttons.add(back);

        changePassword.addActionListener(evt -> changePasswordController.execute(
                accountSettingsViewModel.getState().getUsername(),
                new String(currentPasswordField.getPassword()),
                new String(newPasswordField.getPassword()),
                new String(repeatNewPasswordField.getPassword())
        ));

        // Pressing Enter in any field clicks Change Password
        currentPasswordField.addActionListener(evt -> changePassword.doClick());
        newPasswordField.addActionListener(evt -> changePassword.doClick());
        repeatNewPasswordField.addActionListener(evt -> changePassword.doClick());

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(form);
        this.add(buttons);
    }

    /** What happens when Back is clicked (connected in AppBuilder). */
    public void setOnBack(Runnable action) {
        back.addActionListener(evt -> {
            clearFields();
            action.run();
        });
    }

    public void setChangePasswordController(ChangePasswordController changePasswordController) {
        this.changePasswordController = changePasswordController;
    }

    @Override
    public void stateChanged() {
        final AccountSettingsState state = accountSettingsViewModel.getState();
        if (state.getError() != null) {
            JOptionPane.showMessageDialog(this, state.getError());
            state.setError(null);
        }
        else if (state.getSuccessMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getSuccessMessage());
            state.setSuccessMessage(null);
            clearFields();
        }
    }

    private void clearFields() {
        currentPasswordField.setText("");
        newPasswordField.setText("");
        repeatNewPasswordField.setText("");
    }
}