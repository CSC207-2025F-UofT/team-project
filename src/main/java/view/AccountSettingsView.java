package view;

import interface_adapter.account_settings.AccountSettingsState;
import interface_adapter.account_settings.AccountSettingsViewModel;
import interface_adapter.account_settings.AccountSettingsViewModelListener;
import interface_adapter.account_settings.ChangePasswordController;
import interface_adapter.account_settings.ChangeUsernameController;
import interface_adapter.account_settings.DeleteAccountController;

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
 * Each setting has its own section.
 */
public class AccountSettingsView extends JPanel implements AccountSettingsViewModelListener {

    private final AccountSettingsViewModel accountSettingsViewModel;

    private final JTextField newUsernameField = new JTextField(15);
    private final JPasswordField currentPasswordField = new JPasswordField(15);
    private final JPasswordField newPasswordField = new JPasswordField(15);
    private final JPasswordField repeatNewPasswordField = new JPasswordField(15);
    private final JTextField deleteUsernameField = new JTextField(15);
    private final JPasswordField deletePasswordField = new JPasswordField(15);

    private final JButton changeUsername = new JButton("Change Username");
    private final JButton changePassword = new JButton("Change Password");
    private final JButton deleteAccount = new JButton("Delete Account");
    private final JButton back = new JButton("Back");


    private ChangeUsernameController changeUsernameController;
    private ChangePasswordController changePasswordController;
    private DeleteAccountController deleteAccountController;

    public AccountSettingsView(AccountSettingsViewModel accountSettingsViewModel) {
        this.accountSettingsViewModel = accountSettingsViewModel;
        this.accountSettingsViewModel.addListener(this);

        final JLabel title = new JLabel("Account Settings");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Username section
        final FormPanel usernameForm = new FormPanel();
        usernameForm.addRow("New Username", newUsernameField);
        final JPanel usernameButtons = new JPanel();
        usernameButtons.add(changeUsername);

        // Password section
        final FormPanel passwordForm = new FormPanel();
        passwordForm.addRow("Current Password", currentPasswordField);
        passwordForm.addRow("New Password", newPasswordField);
        passwordForm.addRow("Confirm Password", repeatNewPasswordField);
        final JPanel passwordButtons = new JPanel();
        passwordButtons.add(changePassword);

        // Delete Account section
        final JLabel deleteNote = new JLabel("<html><div style='text-align:center'>"
                + "Deleting your account permanently removes all your data, including your passport.<br>"
                + "This CANNOT be undone. Type your username and password to confirm."
                + "</div></html>");
        final JPanel deleteNotePanel = new JPanel();
        deleteNotePanel.add(deleteNote);
        final FormPanel deleteForm = new FormPanel();
        deleteForm.addRow("Username", deleteUsernameField);
        deleteForm.addRow("Password", deletePasswordField);
        final JPanel deleteButtons = new JPanel();
        deleteButtons.add(deleteAccount);

        final JPanel backButton = new JPanel();
        backButton.add(back);

        changeUsername.addActionListener(evt -> changeUsernameController.execute(
                accountSettingsViewModel.getState().getUsername(),
                newUsernameField.getText().trim()
        ));

        changePassword.addActionListener(evt -> changePasswordController.execute(
                accountSettingsViewModel.getState().getUsername(),
                new String(currentPasswordField.getPassword()),
                new String(newPasswordField.getPassword()),
                new String(repeatNewPasswordField.getPassword())
        ));

        deleteAccount.addActionListener(evt -> deleteAccountController.execute(
                accountSettingsViewModel.getState().getUsername(),
                deleteUsernameField.getText().trim(),
                new String(deletePasswordField.getPassword())
        ));

        // Pressing Enter in a field clicks the button in the same section
        newUsernameField.addActionListener(evt -> changeUsername.doClick());
        currentPasswordField.addActionListener(evt -> changePassword.doClick());
        newPasswordField.addActionListener(evt -> changePassword.doClick());
        repeatNewPasswordField.addActionListener(evt -> changePassword.doClick());
        deleteUsernameField.addActionListener(evt -> deleteAccount.doClick());
        deletePasswordField.addActionListener(evt -> deleteAccount.doClick());

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(Box.createVerticalStrut(10));
        this.add(sectionHeader("Username"));
        this.add(noStretch(usernameForm));
        this.add(noStretch(usernameButtons));
        this.add(Box.createVerticalStrut(10));
        this.add(sectionHeader("Password"));
        this.add(noStretch(passwordForm));
        this.add(noStretch(passwordButtons));
        this.add(Box.createVerticalStrut(10));
        this.add(sectionHeader("Delete Account"));
        this.add(noStretch(deleteNotePanel));
        this.add(noStretch(deleteForm));
        this.add(noStretch(deleteButtons));
        this.add(Box.createVerticalStrut(10));
        this.add(noStretch(backButton));
    }

    /**
     * Makes a section heading: a bold label followed by a line across the screen.
     * @param text the heading text
     * @return the heading panel
     */
    private JPanel sectionHeader(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));

        final JPanel header = new JPanel(new GridBagLayout());
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.insets = new Insets(0, 0, 0, 8);
        header.add(label, labelConstraints);

        final GridBagConstraints lineConstraints = new GridBagConstraints();
        lineConstraints.gridx = 1;
        lineConstraints.weightx = 1;
        lineConstraints.fill = GridBagConstraints.HORIZONTAL;
        header.add(new JSeparator(), lineConstraints);

        return noStretch(header);
    }

    /**
     * Stops BoxLayout from stretching a panel taller than it needs to be,
     * so the sections stay together at the top when the window is big.
     * @param panel the panel
     * @return the same panel
     */
    private JPanel noStretch(JPanel panel) {
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    /** What happens when Back is clicked (connected in AppBuilder). */
    public void setOnBack(Runnable action) {
        back.addActionListener(evt -> {
            clearFields();
            action.run();
        });
    }

    public void setChangeUsernameController(ChangeUsernameController changeUsernameController) {
        this.changeUsernameController = changeUsernameController;
    }

    public void setChangePasswordController(ChangePasswordController changePasswordController) {
        this.changePasswordController = changePasswordController;
    }

    public void setDeleteAccountController(DeleteAccountController deleteAccountController) {
        this.deleteAccountController = deleteAccountController;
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
        else if (state.isConfirmDelete()) {
            state.setConfirmDelete(false);
            final int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete your account? This can't be undone.",
                    "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                deleteAccountController.confirm(
                        state.getUsername(),
                        deleteUsernameField.getText().trim(),
                        new String(deletePasswordField.getPassword()));
            }
        }
    }

    private void clearFields() {
        newUsernameField.setText("");
        currentPasswordField.setText("");
        newPasswordField.setText("");
        repeatNewPasswordField.setText("");
        deleteUsernameField.setText("");
        deletePasswordField.setText("");
    }
}