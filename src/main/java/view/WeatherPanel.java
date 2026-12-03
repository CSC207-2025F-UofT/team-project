package view;

import interface_adapter.weather.WeatherController;
import interface_adapter.weather.WeatherViewModel;
import interface_adapter.weather.WeatherViewModel.CityChoice;
import interface_adapter.weather.WeatherViewModel.State;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.net.URI;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import use_case.weather.WeatherScene;

/** City input, match selection and observable weather feedback in the existing study window. */
public final class WeatherPanel extends JPanel implements AutoCloseable {
    private static final long serialVersionUID = 1L;

    private final WeatherController controller;
    private final WeatherViewModel model;
    private final Consumer<WeatherScene> displayScene;
    private final PropertyChangeListener listener;

    private final JTextField query = new JTextField(16);
    private final JButton search = new JButton("Find City");
    private final JComboBox<CityChoice> choices = new JComboBox<>();
    private final JButton useCity = new JButton("Use City");
    private final JLabel status = new JLabel();
    private boolean busy;
    private Runnable cityConfirmed = () -> { };

    public WeatherPanel(WeatherController controller, WeatherViewModel model, Consumer<WeatherScene> displayScene) {
        super(new BorderLayout(4, 2));
        this.controller = controller;
        this.model = model;
        this.displayScene = displayScene;
        listener = event -> render(model.getState());
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        JLabel cityLabel = new JLabel("City:");
        cityLabel.setLabelFor(query);
        controls.add(cityLabel);
        query.setName("weather-city");
        controls.add(query);
        search.setName("weather-search");
        controls.add(search);
        choices.setName("weather-choices");
        choices.getAccessibleContext().setAccessibleName("Matching cities");
        choices.setPreferredSize(new Dimension(240, choices.getPreferredSize().height));
        controls.add(choices);
        useCity.setName("weather-apply");
        controls.add(useCity);
        status.setName("weather-status");
        status.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        JPanel statusLine = new JPanel(new BorderLayout());
        statusLine.add(status, BorderLayout.CENTER);
        JPanel credits = new JPanel(new FlowLayout(FlowLayout.TRAILING, 4, 0));
        credits.add(sourceLink("Weather: Open-Meteo", URI.create("https://open-meteo.com/")));
        credits.add(sourceLink("Places: GeoNames", URI.create("https://www.geonames.org/")));
        statusLine.add(credits, BorderLayout.EAST);
        add(controls, BorderLayout.NORTH);
        add(statusLine, BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(6, 8, 7, 8));

        search.addActionListener(event -> startSearch());
        query.addActionListener(event -> startSearch());
        choices.addActionListener(event -> {
            Object choice = choices.getSelectedItem();
            choices.setToolTipText(choice == null ? null : choice.toString());
            updateControls();
        });
        useCity.addActionListener(event -> {
            CityChoice choice = (CityChoice) choices.getSelectedItem();
            if (!busy && choice != null) {
                startWork("Getting current weather…");
                controller.select(choice.getCity());
            }
        });
        model.addListener(listener);
        render(model.getState());
    }

    public void onCityConfirmed(Runnable action) {
        cityConfirmed = action;
    }

    public boolean isBusy() {
        return busy;
    }

    public void restoreSavedCity() {
        startWork("Checking for a saved city…");
        controller.restore();
    }

    private void startSearch() {
        if (!busy) {
            startWork("Searching cities…");
            controller.search(query.getText());
        }
    }

    private void startWork(String message) {
        busy = true;
        setStatus(message);
        updateControls();
    }

    private void render(State state) {
        choices.removeAllItems();
        for (CityChoice choice : state.getChoices()) {
            choices.addItem(choice);
        }
        if (!state.getSelectedCityName().isEmpty()) {
            query.setText(state.getSelectedCityName());
            cityConfirmed.run();
        }
        setStatus(state.getStatus());
        state.getScene().ifPresent(displayScene);
        busy = false;
        updateControls();
    }

    private void setStatus(String message) {
        status.setText(message);
        status.setToolTipText(message);
    }

    private JButton sourceLink(String label, URI uri) {
        JButton link = new JButton(label);
        link.setFont(link.getFont().deriveFont(10f));
        link.setForeground(new java.awt.Color(105, 75, 58));
        link.setBorder(BorderFactory.createEmptyBorder(1, 3, 1, 3));
        link.setBorderPainted(false);
        link.setContentAreaFilled(false);
        link.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        link.setToolTipText(uri.toString());
        link.addActionListener(event -> openSource(uri));
        return link;
    }

    private void openSource(URI uri) {
        String title = "Browser unavailable — data source address";
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri);
                return;
            }
        } catch (IOException | SecurityException | UnsupportedOperationException failure) {
            title = "Could not open browser — data source address";
        }
        JTextField address = new JTextField(uri.toString(), 28);
        address.setEditable(false);
        JOptionPane.showMessageDialog(this, address, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateControls() {
        query.setEnabled(!busy);
        search.setEnabled(!busy);
        choices.setEnabled(!busy && choices.getItemCount() > 0);
        useCity.setEnabled(!busy && choices.getSelectedItem() != null);
    }

    @Override
    public void close() {
        model.removeListener(listener);
    }
}
