package views;

import entity.User;

import javax.swing.*;
import java.awt.*;

/**
 * The screen a walker sees right after logging in.
 * It only shows things and reports button clicks; app.AppBuilder decides what each button does.
 */
public class LandingView extends JPanel {

    public LandingView(User user, Runnable onPlanRoute, Runnable onStats, Runnable onFriends, Runnable onLogOut) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setPreferredSize(new Dimension(500, 400));

        // Top: greeting with who is logged in.
        JLabel greeting = new JLabel("Welcome back, " + user.username() + "!", SwingConstants.CENTER);
        greeting.setFont(greeting.getFont().deriveFont(Font.BOLD, 20f));
        add(greeting, BorderLayout.NORTH);

        // Middle: one button per part of the app.
        JPanel menu = new JPanel(new GridLayout(0, 1, 8, 8));
        menu.add(button("Plan a route", onPlanRoute));
        menu.add(button("My stats", onStats));
        menu.add(button("Friends", onFriends));
        menu.add(comingSoon("My walks"));
        menu.add(comingSoon("Leaderboards"));
        menu.add(comingSoon("Recommended routes"));
        add(menu, BorderLayout.CENTER);

        // Bottom: log out.
        JButton logOutButton = new JButton("Log out");
        logOutButton.addActionListener(e -> onLogOut.run());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(logOutButton);
        add(footer, BorderLayout.SOUTH);
    }

    /** A button that runs onClick when pressed. */
    private static JButton button(String text, Runnable onClick) {
        JButton button = new JButton(text);
        button.addActionListener(e -> onClick.run());
        return button;
    }

    /** A greyed-out button for a feature we haven't built yet. */
    private static JButton comingSoon(String text) {
        JButton button = new JButton(text + " (coming soon)");
        button.setEnabled(false);
        return button;
    }
}
