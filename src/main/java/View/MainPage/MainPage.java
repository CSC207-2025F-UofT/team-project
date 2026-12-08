package View.MainPage;

import InterfaceAdapter.EditUserProfile.EditUserProfileState;
import InterfaceAdapter.EditUserProfile.EditUserProfileViewModel;
import InterfaceAdapter.Logout.LogoutController;
import InterfaceAdapter.ViewUserData.ViewUserDataController;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.List;

public class MainPage extends JPanel {
    private static final String TABS_PAGE = "tabs";
    private static final String USER_PAGE = "user";

    private final String currentUsername;
    private final ViewUserDataController viewUserDataController;
    private final LogoutController logoutController;
    private final EditUserProfileViewModel profileViewModel;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final ProfileDisplay ownProfileDisplay = new ProfileDisplay();
    private final ProfileDisplay selectedUserDisplay = new ProfileDisplay();
    private final JLabel selectedUserError = new JLabel();

    /**
     * Empty view constructor for callers that have not yet wired application data.
     * Use the full constructor to load profiles and enable user cards.
     */
    public MainPage() {
        this(Collections.emptyList(), Collections.emptyList(), null, null, null, null);
    }

    public MainPage(List<UserCardData> suggestedMatches,
                    List<UserCardData> currentMatches,
                    String currentUsername,
                    ViewUserDataController viewUserDataController,
                    EditUserProfileViewModel profileViewModel) {
        this(suggestedMatches, currentMatches, currentUsername, viewUserDataController,
                profileViewModel, null);
    }

    public MainPage(List<UserCardData> suggestedMatches,
                    List<UserCardData> currentMatches,
                    String currentUsername,
                    ViewUserDataController viewUserDataController,
                    EditUserProfileViewModel profileViewModel,
                    LogoutController logoutController) {
        this.currentUsername = currentUsername;
        this.viewUserDataController = viewUserDataController;
        this.profileViewModel = profileViewModel;
        this.logoutController = logoutController;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Suggested Matches", createMatchList(suggestedMatches));
        tabs.addTab("Current Matches", createMatchList(currentMatches));
        tabs.addTab("Your Profile", ownProfileDisplay.panel);
        tabs.addChangeListener(event -> {
            if (tabs.getSelectedIndex() == 2) {
                loadOwnProfile();
            }
        });

        pages.add(tabs, TABS_PAGE);
        pages.add(createSelectedUserPage(), USER_PAGE);
        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);
        add(pages, BorderLayout.CENTER);

        if (profileViewModel != null) {
            profileViewModel.addListener(() ->
                    SwingUtilities.invokeLater(this::refreshProfileDisplays));
            refreshProfileDisplays();
        }
        loadOwnProfile();
    }

    private JPanel createMatchList(List<UserCardData> users) {
        JPanel cards = new JPanel();
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));

        if (users == null || users.isEmpty()) {
            cards.add(new JLabel("No matches to display."));
        } else {
            for (UserCardData user : users) {
                JButton card = new JButton(user.getDisplayName() + " — View profile");
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.addActionListener(event -> openUserProfile(user.getUsername()));
                cards.add(card);
                cards.add(Box.createVerticalStrut(8));
            }
        }

        JScrollPane scrollPane = new JScrollPane(cards);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return cards;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Log Out");
        logoutButton.setEnabled(logoutController != null);
        logoutButton.addActionListener(event -> logoutController.execute());
        header.add(logoutButton);
        return header;
    }

    private JPanel createSelectedUserPage() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JButton backButton = new JButton("Back to matches");
        backButton.addActionListener(event -> pageLayout.show(pages, TABS_PAGE));

        JPanel content = new JPanel(new BorderLayout());
        content.add(selectedUserDisplay.panel, BorderLayout.CENTER);
        content.add(selectedUserError, BorderLayout.SOUTH);

        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(backButton, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private void openUserProfile(String username) {
        if (viewUserDataController == null) {
            showError("User profile viewing is not configured.");
            return;
        }

        pageLayout.show(pages, USER_PAGE);
        selectedUserError.setText("");
        viewUserDataController.execute(username);
    }

    private void loadOwnProfile() {
        if (currentUsername != null && viewUserDataController != null) {
            viewUserDataController.execute(currentUsername);
        }
    }

    private void refreshProfileDisplays() {
        EditUserProfileState state = profileViewModel.getState();
        ownProfileDisplay.show(state);
        selectedUserDisplay.show(state);
        selectedUserError.setText(state.getErrorMessage() == null ? "" : state.getErrorMessage());
    }

    private void showError(String message) {
        selectedUserError.setText(message);
        pageLayout.show(pages, USER_PAGE);
    }

    private static class ProfileDisplay {
        private final JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        private final JLabel name = new JLabel();
        private final JLabel age = new JLabel();
        private final JLabel gender = new JLabel();
        private final JLabel occupation = new JLabel();
        private final JLabel biography = new JLabel();
        private final JLabel contact = new JLabel();

        private ProfileDisplay() {
            panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            addRow("Name:", name);
            addRow("Age:", age);
            addRow("Gender:", gender);
            addRow("Occupation:", occupation);
            addRow("Biography:", biography);
            addRow("Contact:", contact);
        }

        private void addRow(String label, JLabel value) {
            panel.add(new JLabel(label));
            panel.add(value);
        }

        private void show(EditUserProfileState state) {
            name.setText(displayValue(state.getFirstName()) + " " + displayValue(state.getLastName()));
            age.setText(state.getAge() == null ? "" : state.getAge().toString());
            gender.setText(displayValue(state.getGender()));
            occupation.setText(displayValue(state.getOccupation()));
            biography.setText(displayValue(state.getBiography()));
            contact.setText(displayValue(state.getContactUrl()));
        }

        private static String displayValue(String value) {
            return value == null ? "" : value;
        }
    }
}
