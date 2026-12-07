package views;

import entity.User;
import use_case.add_friend.AddFriendInteractor;
import use_case.list_friends.ListFriendsInteractor;
import use_case.search_users.SearchUsersInteractor;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** The friends page: search for users by username and add them; your friends are listed on the right. */
public class FriendsView extends JPanel {
    private final JTextField searchField = new JTextField(15);
    private final DefaultListModel<String> results = new DefaultListModel<>();
    private final JList<String> resultsList = new JList<>(results);
    private final DefaultListModel<String> friends = new DefaultListModel<>();
    private final JLabel noFriendsLabel = new JLabel("You haven't added any friends yet.", SwingConstants.CENTER);

    private final User user;
    private final SearchUsersInteractor searchUsersInteractor;
    private final AddFriendInteractor addFriendInteractor;
    private final ListFriendsInteractor listFriendsInteractor;

    public FriendsView(User user, SearchUsersInteractor searchUsersInteractor,
                       AddFriendInteractor addFriendInteractor, ListFriendsInteractor listFriendsInteractor) {
        super(new BorderLayout(10, 10));
        this.user = user;
        this.searchUsersInteractor = searchUsersInteractor;
        this.addFriendInteractor = addFriendInteractor;
        this.listFriendsInteractor = listFriendsInteractor;
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setPreferredSize(new Dimension(560, 400));

        JLabel title = new JLabel("Friends", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridLayout(1, 2, 15, 0));
        columns.add(searchPanel());
        columns.add(friendsPanel());
        add(columns, BorderLayout.CENTER);

        refreshFriends();
    }

    /** Left side: search box, matching usernames, and an Add friend button. */
    private JPanel searchPanel() {
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> search());
        searchField.addActionListener(e -> search()); // pressing Enter also searches

        JPanel searchBar = new JPanel(new BorderLayout(5, 0));
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(searchButton, BorderLayout.EAST);

        JButton addButton = new JButton("Add friend");
        addButton.addActionListener(e -> addSelectedFriend());
        resultsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Find people by username"));
        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultsList), BorderLayout.CENTER);
        panel.add(addButton, BorderLayout.SOUTH);
        return panel;
    }

    /** Right side: the current friends list. */
    private JPanel friendsPanel() {
        noFriendsLabel.setForeground(Color.GRAY);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Your friends"));
        panel.add(new JScrollPane(new JList<>(friends)), BorderLayout.CENTER);
        panel.add(noFriendsLabel, BorderLayout.SOUTH);
        return panel;
    }

    private void search() {
        try {
            List<String> matches = searchUsersInteractor.execute(user.username(), searchField.getText());
            results.clear();
            results.addAll(matches);
            if (matches.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No users found starting with \"" + searchField.getText().trim() + "\".");
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showUnexpectedError(e);
        }
    }

    private void addSelectedFriend() {
        String selected = resultsList.getSelectedValue();
        if (selected == null) {
            showError("Search for someone and click their name first");
            return;
        }
        try {
            String added = addFriendInteractor.execute(user.username(), selected);
            refreshFriends();
            JOptionPane.showMessageDialog(this, added + " is now your friend!");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showUnexpectedError(e);
        }
    }

    /** Reloads the friends list from the database. */
    private void refreshFriends() {
        try {
            friends.clear();
            friends.addAll(listFriendsInteractor.execute(user.username()));
            noFriendsLabel.setVisible(friends.isEmpty());
        } catch (RuntimeException e) {
            showUnexpectedError(e);
        }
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
