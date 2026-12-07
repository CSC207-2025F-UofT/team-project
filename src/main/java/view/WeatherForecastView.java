package view;

import interface_adapter.weather_forecast.WeatherForecastController;
import interface_adapter.weather_forecast.WeatherForecastViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

public class WeatherForecastView extends JPanel
        implements PropertyChangeListener {

    private static final Color PURPLE = new Color(105, 91, 190);
    private static final Color BACKGROUND = new Color(248, 249, 253);
    private static final Color TEXT = new Color(36, 42, 58);
    private static final Color MUTED = new Color(105, 112, 132);

    private final WeatherForecastController controller;
    private final WeatherForecastViewModel viewModel;

    private final JTextField cityField = new JTextField(18);
    private final JButton searchButton = new JButton("Get Weather");

    private final JLabel errorLabel = new JLabel(" ");
    private final JPanel forecastCards = new JPanel(new FlowLayout(
            FlowLayout.LEFT, 10, 8));

    private final CardLayout weatherCardLayout = new CardLayout();
    private final JPanel weatherContent = new JPanel(weatherCardLayout);
    private final JPanel todayCard = new JPanel(new BorderLayout());
    private final JLabel todayCity = new JLabel("Search for a city");
    private final JLabel todayWeather = new JLabel(" ");
    private final JLabel todayTemperature = new JLabel(" ");
    private final JLabel todayIcon = new JLabel("");

    public WeatherForecastView(
            WeatherForecastController controller,
            WeatherForecastViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Title and search controls.
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);

        JLabel title = new JLabel("7-Day Weather Forecast");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 12));
        searchPanel.setOpaque(false);

        cityField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        cityField.setPreferredSize(new Dimension(220, 42));

        searchButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        searchButton.setBackground(PURPLE);
        searchButton.setForeground(Color.WHITE);
        searchButton.setOpaque(true);
        searchButton.setBorderPainted(false);
        searchButton.setFocusPainted(false);
        searchButton.setPreferredSize(new Dimension(175, 42));
        searchButton.setMinimumSize(new Dimension(175, 42));

        searchPanel.add(new JLabel("City:"));
        searchPanel.add(cityField);
        searchPanel.add(searchButton);

        errorLabel.setForeground(new Color(190, 45, 65));
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(title);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(searchPanel);
        topPanel.add(errorLabel);

        add(topPanel, BorderLayout.NORTH);

        // Today's featured card.
        todayCard.setBackground(new Color(215, 229, 255));
        todayCard.setBorder(new EmptyBorder(25, 25, 25, 25));
        todayCard.setPreferredSize(new Dimension(650, 130));

        todayCity.setFont(new Font("SansSerif", Font.BOLD, 25));
        todayCity.setForeground(TEXT);

        todayWeather.setFont(new Font("SansSerif", Font.PLAIN, 15));
        todayWeather.setForeground(MUTED);

        todayTemperature.setFont(new Font("SansSerif", Font.BOLD, 20));
        todayTemperature.setForeground(TEXT);

        JPanel todayText = new JPanel();
        todayText.setOpaque(false);
        todayText.setLayout(new BoxLayout(todayText, BoxLayout.Y_AXIS));
        todayText.add(todayCity);
        todayText.add(Box.createVerticalStrut(10));
        todayText.add(todayWeather);

        todayIcon.setFont(new Font("Apple Color Emoji", Font.PLAIN, 48));
        todayIcon.setHorizontalAlignment(SwingConstants.CENTER);

        todayTemperature.setHorizontalAlignment(SwingConstants.RIGHT);

        todayCard.add(todayText, BorderLayout.WEST);
        todayCard.add(todayIcon, BorderLayout.CENTER);
        todayCard.add(todayTemperature, BorderLayout.EAST);

        // Seven daily forecast cards.
        forecastCards.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(
                forecastCards,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(18);
        scrollPane.setPreferredSize(new Dimension(650, 180));

        JPanel contentPanel = new JPanel(new BorderLayout(0, 25));
        contentPanel.setOpaque(false);

        contentPanel.add(todayCard, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // Switch between the welcome card and actual weather results.
        weatherContent.setOpaque(false);

        weatherContent.add(createWeatherWelcomeCard(), "welcome");
        weatherContent.add(contentPanel, "forecast");

        add(weatherContent, BorderLayout.CENTER);

        // Show the welcome card before the first search.
        weatherCardLayout.show(weatherContent, "welcome");

        searchButton.addActionListener(e -> searchWeather());
        cityField.addActionListener(e -> searchWeather());
    }

    private JPanel createWeatherWelcomeCard() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 225, 242)),
            new EmptyBorder(38, 50, 38, 50)
        ));

        card.setPreferredSize(new Dimension(650, 340));

        JLabel icon = new JLabel("\u2600");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 48));
        icon.setForeground(PURPLE);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel heading = new JLabel("Your forecast starts here");
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
            "Search for a city to explore its 7-day weather outlook."
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 14));
        description.setForeground(MUTED);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel popular = new JLabel("POPULAR DESTINATIONS");
        popular.setFont(new Font("SansSerif", Font.BOLD, 12));
        popular.setForeground(PURPLE);
        popular.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel cityButtons = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 0)
        );
        cityButtons.setOpaque(false);

        cityButtons.add(createCityShortcut("Toronto"));
        cityButtons.add(createCityShortcut("Tokyo"));
        cityButtons.add(createCityShortcut("Paris"));

        card.add(icon);
        card.add(Box.createVerticalStrut(14));
        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(description);
        card.add(Box.createVerticalStrut(30));
        card.add(popular);
        card.add(Box.createVerticalStrut(16));
        card.add(cityButtons);

        wrapper.add(card);
        return wrapper;
    }

    private JButton createCityShortcut(String city) {
        JButton button = new JButton(city);

        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(PURPLE);
        button.setBackground(new Color(240, 235, 250));
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 218, 244)),
            new EmptyBorder(10, 18, 10, 18)
        ));

        button.addActionListener(e -> {
            cityField.setText(city);
            searchWeather();
        });

        return button;
    }

    private void searchWeather() {

        String city = cityField.getText();

        searchButton.setEnabled(false);
        searchButton.setText("Loading...");
        errorLabel.setText(" ");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() {
                controller.execute(city);
                return null;
            }

            @Override
            protected void done() {
                searchButton.setEnabled(true);
                searchButton.setText("Get Weather");
            }
        };

        worker.execute();
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::updateWeather);
        } else {
            updateWeather();
        }
    }

    private void updateWeather() {

        errorLabel.setText(viewModel.getError());
        forecastCards.removeAll();

        List<String> days = viewModel.getForecastDays();

        if (days.isEmpty()) {
            weatherCardLayout.show(weatherContent, "welcome");
            todayCity.setText("Search for a city");
            todayWeather.setText(" ");
            todayIcon.setText("");
            todayIcon.setIcon(null);
            todayTemperature.setText(" ");
        } else {
            weatherCardLayout.show(weatherContent, "forecast");
            todayCity.setText(viewModel.getCity());

            String[] firstDay = days.get(0).split("\\|");

            if (firstDay.length >= 5) {
                todayWeather.setText(firstDay[3].trim());
                todayIcon.setText("");
                todayIcon.setIcon(
                        loadWeatherIcon(firstDay[3].trim(), 72));
                todayTemperature.setText(
                        firstDay[1].trim() + "  /  "
                                + firstDay[2].trim());
            }

            for (String day : days) {
                forecastCards.add(createDayCard(day));
            }
        }

        forecastCards.revalidate();
        forecastCards.repaint();
    }

    private JPanel createDayCard(String day) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 238)),
                new EmptyBorder(15, 10, 15, 10)
        ));

        card.setPreferredSize(new Dimension(160, 190));

        String[] parts = day.split("\\|");

        if (parts.length < 5) {
            return card;
        }

        String date = parts[0].trim();
        String high = parts[1].trim();
        String low = parts[2].trim();
        String weather = parts[3].trim();
        String precipitation = parts[4].trim();

        // Format date.
        String displayDate = date;

        try {
            java.time.LocalDate parsed =
                    java.time.LocalDate.parse(date);

            displayDate = parsed.format(
                    java.time.format.DateTimeFormatter.ofPattern(
                            "EEE, MMM d",
                            java.util.Locale.ENGLISH
                    )
            );
        } catch (java.time.format.DateTimeParseException e) {
            // Keep the original date.
        }

        JLabel dateLabel = new JLabel(displayDate);
        dateLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel iconLabel = new JLabel(loadWeatherIcon(weather, 48));

        JLabel weatherLabel = new JLabel(weather);
        weatherLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel highLabel = new JLabel(high);
        highLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel lowLabel = new JLabel(low);
        lowLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lowLabel.setForeground(MUTED);

        JLabel rainLabel = new JLabel(precipitation);
        rainLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rainLabel.setForeground(PURPLE);

        JLabel[] labels = {
                dateLabel,
                iconLabel,
                weatherLabel,
                highLabel,
                lowLabel,
                rainLabel
        };

        for (JLabel label : labels) {
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(label);
            card.add(Box.createVerticalStrut(7));
        }

        return card;
    }

    private String getWeatherIcon(String description) {

        String weather = description.toLowerCase();

        if (weather.contains("thunder")) {
            return "thunderstorm";
        } else if (weather.contains("snow")) {
            return "snowy";
        } else if (weather.contains("rain")) {
            return "rainy";
        } else if (weather.contains("drizzle")) {
            return "drizzle";
        } else if (weather.contains("fog")) {
            return "foggy";
        } else if (weather.contains("partly")) {
            return "partly_cloudy";
        } else if (weather.contains("cloud")) {
            return "cloudy";
        } else if (weather.contains("clear")) {
            return "clear";
        }

        return "unknown";
    }


    private ImageIcon loadWeatherIcon(
            String description, int size) {

        String filename = getWeatherIcon(description);

        java.net.URL url = getClass().getResource(
                "/weather/" + filename + ".png");

        if (url == null) {
            throw new IllegalStateException(
                    "Weather icon not found: " + filename);
        }

        ImageIcon original = new ImageIcon(url);

        Image scaled = original.getImage().getScaledInstance(
                size, size, Image.SCALE_SMOOTH);

        return new ImageIcon(scaled);
    }
}


