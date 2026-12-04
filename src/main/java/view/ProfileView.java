package view;

import interface_adapter.profile.ProfileController;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.ViewNames;

import javax.swing.*;
import javax.swing.text.View;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class ProfileView extends JPanel implements PropertyChangeListener {
    private final ProfileViewModel profileViewModel;
    private ProfileController profileController;

    private final JTextField nameField = new JTextField(20);
    private final JTextField usernameField = new JTextField(20);
    private final JTextField zipCodeField = new JTextField(20);
    private final JTextField countryCodeField = new JTextField(20);

    private final JButton saveButton = new JButton("Save Changes");
    private final JButton backButton = new JButton("Back");
    private final JButton logoutButton = new JButton("Log Out");
    private final JLabel messageLabel = new JLabel("");

    public ProfileView(ProfileViewModel profileViewModel){
        this.profileViewModel = profileViewModel;
        this.profileViewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(40));
        add(title);
        add(Box.createVerticalStrut(30));

        usernameField.setEditable(false);

        add(createField("Name", nameField));
        add(createField("Username", usernameField));
        add(createField("Zip / Postal Code", zipCodeField));
        add(createField("Country Code", countryCodeField));

        saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(20));
        add(saveButton);
        add(Box.createVerticalStrut(10));
        add(messageLabel);

        add(Box.createVerticalStrut(10));
        add(backButton);
        add(Box.createVerticalStrut(5));
        add(logoutButton);

        saveButton.addActionListener(e -> submit());
        logoutButton.addActionListener(e -> profileController.logout());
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

        profileController.execute(
                nameField.getText(),
                zipCodeField.getText(),
                countryCodeField.getText()
        );
    }

    public void setProfileController(ProfileController controller) {
        this.profileController = controller;
    }

    public void setBackAction(Runnable action) {
        backButton.addActionListener(e -> action.run());
    }

    public String getViewName() {
        return ViewNames.PROFILE;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        ProfileState state = profileViewModel.getState();

        if (state.isSuccess() || state.getMessage().isEmpty()) {
            usernameField.setText(state.getUsername());
            nameField.setText(state.getName());
            zipCodeField.setText(state.getZipCode());
            countryCodeField.setText(state.getCountryCode());
        }

        if (state.isSuccess()) {
            messageLabel.setForeground(new Color(0, 128, 0));
        } else {
            messageLabel.setForeground(Color.RED);
        }

        messageLabel.setText(state.getMessage());
    }
}
