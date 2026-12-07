package views;

import entity.User;
import use_case.view_stats.UserStats;
import use_case.view_stats.ViewStatsInteractor;
import use_case.view_stats.ViewStatsResult;

import javax.swing.*;
import java.awt.*;

/** The stats page: your streak, total distance and total time walking, plus your friends' progress. */
public class StatsView extends JPanel {

    public StatsView(User user, ViewStatsInteractor viewStatsInteractor) {
        super(new BorderLayout(10, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setPreferredSize(new Dimension(500, 420));

        JLabel title = new JLabel(user.username() + "'s stats", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);

        ViewStatsResult stats;
        try {
            stats = viewStatsInteractor.execute(user.username());
        } catch (RuntimeException e) {
            e.printStackTrace(); // full details in the IntelliJ Run console
            add(greyMessage("Couldn't load your stats right now."), BorderLayout.CENTER);
            return;
        }

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.add(myStatsPanel(stats.you()), BorderLayout.NORTH);
        content.add(friendsPanel(stats), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    /** Three boxes side by side: streak, distance, time. */
    private static JPanel myStatsPanel(UserStats you) {
        JPanel tiles = new JPanel(new GridLayout(1, 3, 10, 0));
        tiles.add(statTile("Current streak", formatStreak(you.streakDays())));
        tiles.add(statTile("Total distance", formatDistance(you.totalDistanceMeters())));
        tiles.add(statTile("Time walking", formatTime(you.totalTimeSeconds())));
        return tiles;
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
    private static JComponent friendsPanel(ViewStatsResult stats) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        JLabel heading = new JLabel("Friends' progress");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 15f));
        panel.add(heading, BorderLayout.NORTH);

        if (stats.friends().isEmpty()) {
            panel.add(greyMessage("Add friends to see their progress"), BorderLayout.CENTER);
            return panel;
        }

        JPanel rows = new JPanel(new GridLayout(0, 3, 10, 6));
        rows.add(bold("Friend"));
        rows.add(bold("Streak"));
        rows.add(bold("Distance"));
        for (UserStats friend : stats.friends()) {
            rows.add(new JLabel(friend.username()));
            rows.add(new JLabel(formatStreak(friend.streakDays())));
            rows.add(new JLabel(formatDistance(friend.totalDistanceMeters())));
        }
        // Keep the rows at the top and let a long friends list scroll.
        JPanel top = new JPanel(new BorderLayout());
        top.add(rows, BorderLayout.NORTH);
        panel.add(new JScrollPane(top), BorderLayout.CENTER);
        return panel;
    }

    /** "1 day" or "5 days". */
    static String formatStreak(int days) {
        return days + (days == 1 ? " day" : " days");
    }

    /** Metres shown as kilometres with one decimal, e.g. 1845 -> "1.8 km". */
    static String formatDistance(double meters) {
        return String.format("%.1f km", meters / 1000);
    }

    /** Seconds shown as "20 min" or "1 h 5 min". */
    static String formatTime(long seconds) {
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + " min";
        }
        return (minutes / 60) + " h " + (minutes % 60) + " min";
    }

    private static JLabel greyMessage(String text) {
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
