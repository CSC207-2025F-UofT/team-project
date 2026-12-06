
package view;

import javax.swing.*;
import java.awt.*;

public class DashboardView extends JPanel {

    private final JLabel welcomeLabel =
            new JLabel("Welcome to Roamly!");

    public DashboardView(Runnable openJournal,
                         Runnable openCurrency,
                         Runnable openWeather,
                         Runnable logout) {

        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Roamly");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        JButton logoutButton = new JButton("Logout");

        header.add(title, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS));

        content.setBorder(
                BorderFactory.createEmptyBorder(40, 40, 40, 40));

        welcomeLabel.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Plan your travels and record your memories.");

        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton journalButton = new JButton("Write Journal Entry");
        journalButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton currencyButton = new JButton("Currency Conversion");
        currencyButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton weatherButton = new JButton("Weather Forecast");
        weatherButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(welcomeLabel);
        content.add(Box.createVerticalStrut(15));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(30));
        content.add(journalButton);
        content.add(Box.createVerticalStrut(15));
        content.add(currencyButton);
        content.add(Box.createVerticalStrut(15));
        content.add(weatherButton);

        add(content, BorderLayout.CENTER);

        journalButton.addActionListener(e -> openJournal.run());
        currencyButton.addActionListener(e -> openCurrency.run());
        weatherButton.addActionListener(e -> openWeather.run());
        logoutButton.addActionListener(e -> logout.run());
    }

    public void setUsername(String username) {
        welcomeLabel.setText("Welcome, " + username + "!");
    }
}
