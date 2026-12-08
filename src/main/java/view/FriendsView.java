package view;

import entity.PuzzleType;
import entity.Solve;
import interface_adapter.friends.FriendsController;
import interface_adapter.friends.FriendsState;
import interface_adapter.friends.FriendsViewModel;
import interface_adapter.friends.FriendsViewModelListener;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.List;
import java.util.Locale;

/**
 * Friends screen: a leaderboard of you and your friends for today's daily scramble,
 * a field to send friend requests, and boxes for pending (sent) and incoming requests.
 */
public class FriendsView extends JPanel implements FriendsViewModelListener {
    private static final Color ERROR_COLOR = new Color(0xB00020);
    private static final Color SUCCESS_COLOR = new Color(0x1B7F3B);

    private final FriendsController controller;

    private final JComboBox<PuzzleType> puzzleSelector = new JComboBox<>(PuzzleType.values());
    private final JLabel leaderboardTitle = new JLabel("Friends leaderboard");

    private final DefaultTableModel leaderboardModel = new DefaultTableModel(
            new String[]{"Rank", "Player", "Time"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTextField searchField = new JTextField(10);
    private final JButton addButton = new JButton("Add");
    private final JLabel messageLabel = new JLabel(" ");

    private final DefaultListModel<String> pendingModel = new DefaultListModel<>();
    private final DefaultListModel<String> incomingModel = new DefaultListModel<>();
    private final JList<String> incomingList = new JList<>(incomingModel);
    private final JButton acceptButton = new JButton("Accept");
    private final JButton declineButton = new JButton("Decline");

    private boolean lastMessageWasError;

    public FriendsView(FriendsViewModel viewModel, FriendsController controller, Runnable onBack) {
        this.controller = controller;
        viewModel.addListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        puzzleSelector.setSelectedItem(PuzzleType.THREE);
        incomingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildHeading(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
        center.add(buildLeaderboardPanel());
        center.add(buildRequestsPanel());
        add(center, BorderLayout.CENTER);

        JButton backButton = new JButton("Back");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(backButton);
        add(footer, BorderLayout.SOUTH);

        puzzleSelector.addActionListener(e -> {
            messageLabel.setText(" ");
            reload();
        });
        addButton.addActionListener(e -> sendRequest());
        searchField.addActionListener(e -> sendRequest());
        acceptButton.addActionListener(e -> respond(true));
        declineButton.addActionListener(e -> respond(false));
        backButton.addActionListener(e -> onBack.run());

        // Reload every time this screen is opened so new solves and requests show up.
        addHierarchyListener(event -> {
            boolean showingChanged = (event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0;
            if (showingChanged && isShowing()) {
                messageLabel.setText(" ");
                reload();
            }
        });
    }

    private JPanel buildHeading() {
        JLabel title = new JLabel("Friends", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Event:"));
        filters.add(puzzleSelector);

        JPanel heading = new JPanel(new BorderLayout());
        heading.add(title, BorderLayout.NORTH);
        heading.add(filters, BorderLayout.SOUTH);
        return heading;
    }

    private JPanel buildLeaderboardPanel() {
        leaderboardTitle.setFont(leaderboardTitle.getFont().deriveFont(Font.BOLD));

        JTable table = new JTable(leaderboardModel);
        table.setFillsViewportHeight(true);
        table.setRowSelectionAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        JPanel addRow = new JPanel(new BorderLayout(5, 0));
        addRow.add(new JLabel("Add friend:"), BorderLayout.WEST);
        addRow.add(searchField, BorderLayout.CENTER);
        addRow.add(addButton, BorderLayout.EAST);

        JPanel south = new JPanel(new BorderLayout(0, 4));
        south.add(addRow, BorderLayout.NORTH);
        south.add(messageLabel, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(leaderboardTitle, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRequestsPanel() {
        JPanel pendingBox = new JPanel(new BorderLayout());
        pendingBox.setBorder(BorderFactory.createTitledBorder("Pending requests (sent by you)"));
        pendingBox.add(new JScrollPane(new JList<>(pendingModel)), BorderLayout.CENTER);

        JPanel incomingButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        incomingButtons.add(acceptButton);
        incomingButtons.add(declineButton);

        JPanel incomingBox = new JPanel(new BorderLayout());
        incomingBox.setBorder(BorderFactory.createTitledBorder("Incoming requests"));
        incomingBox.add(new JScrollPane(incomingList), BorderLayout.CENTER);
        incomingBox.add(incomingButtons, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 10));
        panel.add(pendingBox);
        panel.add(incomingBox);
        return panel;
    }

    private PuzzleType selectedPuzzle() {
        return (PuzzleType) puzzleSelector.getSelectedItem();
    }

    private void reload() {
        controller.load(selectedPuzzle());
    }

    private void sendRequest() {
        controller.sendRequest(searchField.getText(), selectedPuzzle());
        if (!lastMessageWasError) {
            searchField.setText("");
        }
    }

    private void respond(boolean accept) {
        String requester = incomingList.getSelectedValue();
        if (requester == null) {
            showMessage("Select an incoming request first.", true);
            return;
        }
        controller.respondToRequest(requester, accept, selectedPuzzle());
    }

    private void showMessage(String message, boolean isError) {
        lastMessageWasError = isError;
        messageLabel.setForeground(isError ? ERROR_COLOR : SUCCESS_COLOR);
        messageLabel.setText(message);
    }

    @Override
    public void friendsStateChanged(FriendsState state) {
        if (state.getMessage() != null) {
            showMessage(state.getMessage(), state.isMessageError());
        }
        showLeaderboard(state);
        fill(pendingModel, state.getOutgoingRequests());
        fill(incomingModel, state.getIncomingRequests());
    }

    private void showLeaderboard(FriendsState state) {
        if (state.getPuzzleType() != null && state.getDate() != null) {
            leaderboardTitle.setText(state.getPuzzleType() + " leaderboard - " + state.getDate());
        }

        leaderboardModel.setRowCount(0);
        int rank = 1;
        for (Solve solve : state.getRankedSolves()) {
            leaderboardModel.addRow(new Object[]{
                    rank++,
                    label(solve.getUsername(), state.getCurrentUsername()),
                    String.format(Locale.ROOT, "%.3f s", solve.getSolveTime() / 1000.0)
            });
        }
        for (String name : state.getUsersWithoutSolve()) {
            leaderboardModel.addRow(new Object[]{
                    "-", label(name, state.getCurrentUsername()), "No solve yet"
            });
        }
    }

    private static String label(String name, String currentUsername) {
        return name.equals(currentUsername) ? name + " (you)" : name;
    }

    private static void fill(DefaultListModel<String> model, List<String> names) {
        model.clear();
        for (String name : names) {
            model.addElement(name);
        }
    }
}