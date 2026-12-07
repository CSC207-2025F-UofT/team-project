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
        JPanel section = RoamlyStyle.surface(new BorderLayout(0, 10), 16);
        JButton button = new JButton(title);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.addActionListener(event -> open.run());
        section.add(button, BorderLayout.NORTH);
        JLabel detail = new JLabel(description);
        detail.setForeground(RoamlyStyle.MUTED);
        detail.setVerticalAlignment(SwingConstants.TOP);
        section.add(detail, BorderLayout.CENTER);
        return section;
    }

    public void setUsername(String username) {
        welcomeLabel.setText(username.isEmpty() ? "Welcome to Roamly" : "Welcome, " + username);
    }
}
