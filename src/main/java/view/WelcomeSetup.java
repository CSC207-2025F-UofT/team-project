package view;

import interface_adapter.companion.CompanionController;
import interface_adapter.weather.WeatherController;
import interface_adapter.weather.WeatherViewModel;
import interface_adapter.weather.WeatherViewModel.CityChoice;
import interface_adapter.weather.WeatherViewModel.State;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import use_case.weather.WeatherScene;

/** First-use view; name and weather work are delegated to existing asynchronous controllers. */
public final class WelcomeSetup extends JPanel implements AutoCloseable {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(93, 65, 53);
    private static final Color SAGE = new Color(204, 215, 179);
    private final JTextField name = new JTextField(20);
    private final JTextField query = new JTextField(20);
    private final JComboBox<CityChoice> choices = new JComboBox<>();
    private final JLabel nameError = label(" ", 12, false);
    private final JLabel status = label("Search for a city or set it later.", 12, false);
    private final JButton search = button("Search");
    private final JButton enter = button("Enter study room");
    private final JButton later = button("Set city later");
    private final CompanionController companion;
    private final WeatherController weather;
    private final WeatherViewModel weatherModel;
    private final WeatherPanel weatherPanel;
    private final Runnable finish;
    private final boolean existingCity;
    private final PropertyChangeListener listener;
    private boolean working;
    private boolean waitingCity;
    private boolean searching;
    private String searchText = "";

    public WelcomeSetup(String savedName, boolean hasCity, CompanionController companion,
            WeatherController weather, WeatherViewModel weatherModel, WeatherPanel weatherPanel, Runnable finish) {
        super(new BorderLayout());
        this.companion = companion;
        this.weather = weather;
        this.weatherModel = weatherModel;
        this.weatherPanel = weatherPanel;
        this.finish = finish;
        this.existingCity = hasCity;
        setPreferredSize(new Dimension(1100, 700));

        JPanel background = new RoomBackground();
        background.setLayout(new GridBagLayout());
        JPanel card = new Card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        card.setPreferredSize(new Dimension(540, 535));

        JLabel cat = new JLabel(new javax.swing.ImageIcon(loadLuna().getScaledInstance(62, 70, Image.SCALE_SMOOTH)));
        cat.setAlignmentX(CENTER_ALIGNMENT);
        card.add(cat);
        JLabel title = label("Welcome to your study room", 20, true);
        title.setAlignmentX(CENTER_ALIGNMENT);
        card.add(title);
        JLabel subtitle = label("A cozy place to focus with Luna.", 13, false);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(12));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setAlignmentX(CENTER_ALIGNMENT);

        JLabel nameLabel = label("Your name", 13, true);
        nameLabel.setLabelFor(name);
        form.add(nameLabel);
        name.setName("welcome-name");
        name.setText(savedName == null ? "" : savedName);
        styleField(name);
        form.add(name);
        nameError.setName("welcome-name-error");
        form.add(nameError);
        form.add(Box.createVerticalStrut(5));

        JLabel cityLabel = label("Your city", 13, true);
        cityLabel.setLabelFor(query);
        form.add(cityLabel);
        form.add(label("Used to match the window view to your weather.", 12, false));
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(LEFT_ALIGNMENT);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        query.setName("welcome-city");
        styleField(query);
        search.setName("welcome-search");
        searchRow.add(query, BorderLayout.CENTER);
        searchRow.add(search, BorderLayout.EAST);
        form.add(searchRow);
        form.add(Box.createVerticalStrut(6));

        JPanel results = new JPanel(new BorderLayout());
        results.setOpaque(false);
        results.setAlignmentX(LEFT_ALIGNMENT);
        results.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        results.setPreferredSize(new Dimension(400, 34));
        choices.setName("welcome-choices");
        choices.getAccessibleContext().setAccessibleName("Matching cities");
        choices.setVisible(false);
        results.add(choices, BorderLayout.CENTER);
        form.add(results);
        status.setName("welcome-status");
        form.add(status);
        card.add(form);
        card.add(Box.createVerticalStrut(8));
        enter.setBackground(new Color(166, 184, 142));
        later.setBackground(new Color(244, 239, 219));
        enter.setName("welcome-continue");
        later.setName("welcome-city-later");
        enter.setAlignmentX(CENTER_ALIGNMENT);
        later.setAlignmentX(CENTER_ALIGNMENT);
        card.add(enter);
        card.add(Box.createVerticalStrut(5));
        card.add(later);
        card.add(Box.createVerticalStrut(8));
        JLabel hint = label("You can change these later in Settings.", 11, false);
        hint.setAlignmentX(CENTER_ALIGNMENT);
        card.add(hint);
        JLabel credits = label("Weather: Open-Meteo  ·  Places: GeoNames", 10, false);
        credits.setAlignmentX(CENTER_ALIGNMENT);
        credits.getAccessibleContext().setAccessibleDescription(
                "Weather data from Open-Meteo and place data from GeoNames.");
        card.add(credits);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(12, 12, 12, 12);
        background.add(card, constraints);
        JScrollPane scroll = new JScrollPane(background);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        query.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { clearSelection(); }
            public void removeUpdate(DocumentEvent event) { clearSelection(); }
            public void changedUpdate(DocumentEvent event) { clearSelection(); }
        });
        search.addActionListener(event -> search());
        query.addActionListener(event -> search());
        name.addActionListener(event -> submit(false));
        enter.addActionListener(event -> submit(false));
        later.addActionListener(event -> submit(true));
        listener = event -> weatherChanged(weatherModel.getState());
        weatherModel.addListener(listener);
        if (weatherPanel.isBusy()) {
            status.setText("Checking saved weather…");
        }
    }

    private static Image loadLuna() {
        try {
            return ImageIO.read(WelcomeSetup.class.getResource("/art/luna.png"));
        } catch (IOException failure) {
            throw new IllegalStateException("Could not load Luna artwork", failure);
        }
    }

    private static JLabel label(String text, int size, boolean bold) {
        JLabel result = new JLabel(text);
        result.setForeground(INK);
        result.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        result.setAlignmentX(LEFT_ALIGNMENT);
        return result;
    }

    private static JButton button(String text) {
        JButton result = new JButton(text);
        result.setBackground(SAGE);
        result.setForeground(INK);
        result.setOpaque(true);
        result.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(157, 135, 112)),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        return result;
    }

    private static void styleField(JTextField field) {
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setForeground(INK);
        field.setBackground(new Color(255, 251, 242));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(174, 149, 130)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
    }

    private void clearSelection() {
        choices.removeAllItems();
        choices.setVisible(false);
        if (!working) {
            status.setText("Search and select a city, or set it later.");
        }
    }

    private void search() {
        if (working || weatherPanel.isBusy()) {
            status.setText("Searching… please wait.");
            return;
        }
        searchText = query.getText();
        choices.removeAllItems();
        choices.setVisible(false);
        searching = true;
        setWorking(true);
        status.setText("Searching…");
        weather.search(searchText);
    }

    private void submit(boolean skipCity) {
        if (working || weatherPanel.isBusy()) {
            status.setText("Please wait for the current request.");
            return;
        }
        String value = name.getText().strip();
        if (value.isBlank()) {
            nameError.setText("Please enter your name.");
            name.requestFocusInWindow();
            return;
        }
        CityChoice city = (CityChoice) choices.getSelectedItem();
        if (!skipCity && city == null && (!existingCity || !query.getText().isBlank())) {
            status.setText("Search for a city and select a result, or set it later.");
            return;
        }
        nameError.setText(" ");
        setWorking(true);
        status.setText("Saving your name…");
        companion.saveUserName(value, error -> {
            if (error != null) {
                nameError.setText("Could not save your name. Please retry.");
                nameError.setToolTipText(error);
                setWorking(false);
            } else if (skipCity || city == null) {
                finish.run();
            } else {
                waitingCity = true;
                status.setText("Saving your city and checking weather…");
                weather.select(city.getCity());
            }
        });
    }

    private void weatherChanged(State state) {
        if (waitingCity) {
            waitingCity = false;
            if (!state.getSelectedCityName().isEmpty()) {
                finish.run();
            } else {
                status.setText(state.getStatus());
                setWorking(false);
            }
        } else if (searching) {
            searching = false;
            setWorking(false);
            if (!query.getText().equals(searchText)) {
                clearSelection();
                status.setText("Search again for the current city text.");
                return;
            }
            choices.removeAllItems();
            for (CityChoice choice : state.getChoices()) {
                choices.addItem(choice);
            }
            choices.setSelectedIndex(-1);
            choices.setVisible(choices.getItemCount() > 0);
            status.setText(choices.getItemCount() > 0 ? "Select a city from the results." : state.getStatus());
        } else if (!working) {
            status.setText(state.getStatus());
        }
    }

    private void setWorking(boolean busy) {
        working = busy;
        name.setEnabled(!busy);
        query.setEnabled(!busy);
        search.setEnabled(!busy);
        choices.setEnabled(!busy);
        enter.setEnabled(!busy);
        later.setEnabled(!busy);
    }

    @Override
    public void close() {
        weatherModel.removeListener(listener);
    }

    private static final class RoomBackground extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Image image = new WeatherBackgrounds().imageFor(WeatherScene.DEFAULT);

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            double scale = Math.max((double) getWidth() / image.getWidth(this),
                    (double) getHeight() / image.getHeight(this));
            int width = (int) Math.round(image.getWidth(this) * scale);
            int height = (int) Math.round(image.getHeight(this) * scale);
            graphics.drawImage(image, (getWidth() - width) / 2, (getHeight() - height) / 2,
                    width, height, this);
        }
    }

    private static final class Card extends JPanel {
        private static final long serialVersionUID = 1L;

        Card() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(255, 249, 235, 247));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            g.setColor(new Color(157, 124, 105));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
