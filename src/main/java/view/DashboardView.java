package view;

import javax.swing.*;
import java.awt.*;

public class DashboardView extends JPanel {
    private final JLabel welcomeLabel = RoamlyStyle.heading("Welcome to Roamly", 30);

    public DashboardView(
            Runnable openJournal,
            Runnable openCreateTrip,
            Runnable openMyTrips,
            Runnable openCurrency,
            Runnable openWeather,
            Runnable logout) {
        setLayout(new BorderLayout());
        setBackground(RoamlyStyle.BACKGROUND);

        JButton logoutButton = new JButton("Sign out");
        logoutButton.addActionListener(event -> logout.run());
        add(RoamlyStyle.header(logoutButton, false), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 24));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        JPanel intro = new JPanel(new BorderLayout(12, 7));
        intro.setOpaque(false);
        intro.add(welcomeLabel, BorderLayout.CENTER);
        JLabel subtitle = new JLabel("Plan your trips and keep track of the details.");
        subtitle.setForeground(RoamlyStyle.MUTED);
        intro.add(subtitle, BorderLayout.SOUTH);

        JButton createTrip = new JButton("New trip");
        RoamlyStyle.primary(createTrip);
        createTrip.addActionListener(event -> openCreateTrip.run());
        intro.add(createTrip, BorderLayout.EAST);
        content.add(intro, BorderLayout.NORTH);

        JPanel sections = new JPanel(new GridLayout(2, 2, 14, 14));
        sections.setOpaque(false);
        sections.add(section("My Trips", "Manage itineraries and packing lists.", openMyTrips));
        sections.add(section("Travel Journal", "Choose a trip to write or export its journal.", openJournal));
        sections.add(section("Weather", "Look up a forecast for your destination.", openWeather));
        sections.add(section("Currency Converter", "Check what an amount is worth abroad.", openCurrency));
        content.add(sections, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }


    private JPanel section(String title, String description, Runnable open) {
        JPanel card = RoamlyStyle.surface(new BorderLayout(0, 12), 20);

        // Purple icon container
        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setBackground(new Color(239, 235, 250));
        iconBox.setPreferredSize(new Dimension(54, 54));

        String symbol;
        switch (title) {
            case "My Trips":
                symbol = "\u2708";
                break;
            case "Travel Journal":
                symbol = "\u270E";
                break;
            case "Weather":
                symbol = "\u2600";
                break;
            default:
                symbol = "$";
        }

        JLabel icon = new JLabel(symbol);
        icon.setFont(new Font("SansSerif", Font.BOLD, 25));
        icon.setForeground(RoamlyStyle.ACCENT);
        iconBox.add(icon);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        top.add(iconBox);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        JLabel heading = RoamlyStyle.heading(title, 20);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(description);
        subtitle.setForeground(RoamlyStyle.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        details.add(heading);
        details.add(Box.createVerticalStrut(10));
        details.add(subtitle);

        JLabel explore = new JLabel("Explore  \u2192");
        explore.setFont(new Font("SansSerif", Font.BOLD, 13));
        explore.setForeground(RoamlyStyle.ACCENT);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(explore);

        card.add(top, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        // Keep Andrew's original navigation callback.
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                open.run();
            }
        });

        return card;
    }

    public void setUsername(String username) {
        welcomeLabel.setText(username.isEmpty() ? "Welcome to Roamly" : "Welcome, " + username);
    }
}
