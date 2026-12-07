package views;

import entity.User;
import use_case.list_friends.ListFriendsInteractor;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * The stats page: your streak, total distance and total time walking, plus your friends' progress.
 * Walk data isn't stored yet, so every number shows NO_DATA until walk tracking is built.
 */
public class StatsView extends JPanel {
    private static final String NO_DATA = "—";

    public StatsView(User user, ListFriendsInteractor listFriendsInteractor) {
        super(new BorderLayout(10, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setPreferredSize(new Dimension(500, 420));

        JLabel title = new JLabel(user.username() + "'s stats", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.add(myStatsPanel(), BorderLayout.NORTH);
        content.add(friendsPanel(user, listFriendsInteractor), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    /** Three boxes side by side: streak, distance, time. */
    private JPanel myStatsPanel() {
        JPanel tiles = new JPanel(new GridLayout(1, 3, 10, 0));
        tiles.add(statTile("Current streak", NO_DATA + " days"));
        tiles.add(statTile("Total distance", NO_DATA + " km"));
        tiles.add(statTile("Time walking", NO_DATA));

        JLabel note = new JLabel("Walk tracking is coming soon.", SwingConstants.CENTER);
        note.setForeground(Color.GRAY);

        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.add(tiles, BorderLayout.CENTER);
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel statTile(String label, String value) {
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 18f));

        JPanel tile = new JPanel(new GridLayout(2, 1));
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        tile.add(valueLabel);
        tile.add(new JLabel(label, SwingConstants.CENTER));
        return tile;
    }

    /** A table of friends with their streak and distance, or a hint if there are no friends yet. */
    private JComponent friendsPanel(User user, ListFriendsInteractor listFriendsInteractor) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        JLabel heading = new JLabel("Friends' progress");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 15f));
        panel.add(heading, BorderLayout.NORTH);

        List<String> friends;
        try {
            friends = listFriendsInteractor.execute(user.username());
        } catch (RuntimeException e) {
            e.printStackTrace(); // full details in the IntelliJ Run console
            panel.add(centredMessage("Couldn't load your friends right now."), BorderLayout.CENTER);
            return panel;
        }

        if (friends.isEmpty()) {
            panel.add(centredMessage("Add friends to see their progress"), BorderLayout.CENTER);
            return panel;
        }

        JPanel rows = new JPanel(new GridLayout(0, 3, 10, 6));
        rows.add(bold("Friend"));
        rows.add(bold("Streak"));
        rows.add(bold("Distance"));
        for (String friend : friends) {
            rows.add(new JLabel(friend));
            rows.add(new JLabel(NO_DATA + " days"));
            rows.add(new JLabel(NO_DATA + " km"));
        }
        // Keep the rows at the top and let a long friends list scroll.
        JPanel top = new JPanel(new BorderLayout());
        top.add(rows, BorderLayout.NORTH);
        panel.add(new JScrollPane(top), BorderLayout.CENTER);
        return panel;
    }

    private static JLabel centredMessage(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.GRAY);
        return label;
    }

    private static JLabel bold(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        return label;
    }
}
