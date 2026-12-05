package view;

import interface_adapter.find_restaurants.FindRestaurantsController;
import interface_adapter.find_restaurants.FindRestaurantsState;
import interface_adapter.find_restaurants.FindRestaurantsViewModel;
import interface_adapter.find_restaurants.FindRestaurantsViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** The Find Restaurants Nearby screen. */
public class FindRestaurantsView extends JPanel implements FindRestaurantsViewModelListener {
    private final FindRestaurantsViewModel viewModel;
    private FindRestaurantsController controller;

    private final JComboBox<String> countryBox = new JComboBox<>();
    private final Map<String, String> codesByName = new HashMap<>();
    private final Map<String, String> namesByCode = new HashMap<>();
    private final JTextField addressField = new JTextField(25);
    private final JTextField radiusField = new JTextField("2", 4);
    private final JButton searchButton = new JButton(FindRestaurantsViewModel.SEARCH_BUTTON_LABEL);
    private final JButton backButton = new JButton(FindRestaurantsViewModel.BACK_BUTTON_LABEL);
    private final JButton backToDiscoverButton =
            new JButton(FindRestaurantsViewModel.BACK_TO_DISCOVER_BUTTON_LABEL);
    private final JButton locationButton = new JButton("Use my location");
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel matchedLabel = new JLabel(" ");

    /**
     * Builds the screen and registers it to hear about state changes.
     *
     * @param viewModel the view model holding this screen's state
     * @param countryNamesByCode country names keyed by their ISO alpha-3 codes
     */
    public FindRestaurantsView(
            FindRestaurantsViewModel viewModel, Map<String, String> countryNamesByCode) {
        this.viewModel = viewModel;
        viewModel.addListener(this);

        for (Map.Entry<String, String> entry : countryNamesByCode.entrySet()) {
            codesByName.put(entry.getValue(), entry.getKey());
            namesByCode.put(entry.getKey(), entry.getValue());
            countryBox.addItem(entry.getValue());
        }

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        final JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel(FindRestaurantsViewModel.COUNTRY_LABEL + ":"));
        top.add(countryBox);
        top.add(new JLabel(FindRestaurantsViewModel.ADDRESS_LABEL + ":"));
        top.add(addressField);
        top.add(new JLabel(FindRestaurantsViewModel.RADIUS_LABEL + ":"));
        top.add(radiusField);
        top.add(searchButton);
        top.add(locationButton);

        final JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(matchedLabel, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        add(new JScrollPane(new JList<>(listModel)), BorderLayout.CENTER);

        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        backToDiscoverButton.setVisible(false); // shown only when opened from Discover
        buttons.add(backToDiscoverButton);
        buttons.add(backButton);

        final JPanel bottom = new JPanel(new BorderLayout());
        errorLabel.setForeground(Color.RED);
        bottom.add(errorLabel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        countryBox.addActionListener(
                event -> {
                    final String name = (String) countryBox.getSelectedItem();
                    if (name != null) {
                        viewModel.selectCountry(codesByName.get(name));
                    }
                });

        addressField
                .getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            @Override
                            public void insertUpdate(DocumentEvent e) {
                                viewModel.getState().setAddress(addressField.getText());
                            }

                            @Override
                            public void removeUpdate(DocumentEvent e) {
                                viewModel.getState().setAddress(addressField.getText());
                            }

                            @Override
                            public void changedUpdate(DocumentEvent e) {
                                viewModel.getState().setAddress(addressField.getText());
                            }
                        });

        searchButton.addActionListener(event -> search(false));
        locationButton.addActionListener(event -> search(true));

        // sync the state with the country the dropdown starts on
        final String first = (String) countryBox.getSelectedItem();
        if (first != null) {
            viewModel.selectCountry(codesByName.get(first));
        }
    }

    /** Runs the search on a background thread so the window stays responsive. */
    private void search(boolean useCurrentLocation) {
        if (controller == null) {
            return;
        }
        final double radius;
        try {
            radius = Double.parseDouble(radiusField.getText().trim());
        } catch (NumberFormatException ex) {
            errorLabel.setText("Radius must be a number.");
            return;
        }
        final FindRestaurantsState state = viewModel.getState();
        state.setRadiusKm(radius);
        final String isoCode = state.getIsoCode();
        final String address = state.getAddress().trim();

        final int startedAt = viewModel.getGeneration();
        setSearching(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                if (useCurrentLocation) {
                    controller.executeWithCurrentLocation(isoCode, radius);
                } else {
                    controller.execute(isoCode, address, radius);
                }
                return null;
            }

            @Override
            protected void done() {
                setSearching(false);
                if (viewModel.getGeneration() != startedAt) {
                    viewModel.reset(); // a logout happened mid-search: drop the late results
                    return;
                }
                try {
                    get();
                } catch (InterruptedException | ExecutionException ex) {
                    listModel.clear();
                    errorLabel.setText("Something went wrong. Please try again.");
                }
            }
        }.execute();
    }

    private void setSearching(boolean searching) {
        locationButton.setEnabled(!searching);
        searchButton.setEnabled(!searching);
        countryBox.setEnabled(!searching);
        addressField.setEnabled(!searching);
        radiusField.setEnabled(!searching);
        if (searching) {
            errorLabel.setText(" ");
            matchedLabel.setText(" ");
            listModel.clear();
            listModel.addElement("Searching...");
        }
    }

    /**
     * Sets the controller that runs the search.
     *
     * @param controller the find restaurants controller
     */
    public void setFindRestaurantsController(FindRestaurantsController controller) {
        this.controller = controller;
    }

    /**
     * Sets what happens when the back button is pressed.
     *
     * @param action the action to run
     */
    public void setOnBack(Runnable action) {
        backButton.addActionListener(event -> action.run());
    }

    /**
     * Sets what happens when Back to Discover Dishes is pressed.
     *
     * @param action the action to run
     */
    public void setOnBackToDiscover(Runnable action) {
        backToDiscoverButton.addActionListener(event -> action.run());
    }

    @Override
    public void stateChanged() {
        // the presenter may call this from the background thread
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        final FindRestaurantsState state = viewModel.getState();
        showCountry(state.getIsoCode());
        if (!addressField.getText().equals(state.getAddress())) {
            addressField.setText(state.getAddress());
        }
        listModel.clear();
        state.getResultLines().forEach(listModel::addElement);
        errorLabel.setText(state.getErrorMessage().isEmpty() ? " " : state.getErrorMessage());
        matchedLabel.setText(
                state.getMatchedLocation().isEmpty()
                        ? " "
                        : "Searching near: " + state.getMatchedLocation());
        backToDiscoverButton.setVisible(state.isOpenedFromDiscover());
    }

    /**
     * Selects the given country in the dropdown.
     *
     * @param isoCode the ISO alpha-3 code of the country
     */
    public void showCountry(String isoCode) {
        final String name = namesByCode.get(isoCode);
        if (name != null && !name.equals(countryBox.getSelectedItem())) {
            countryBox.setSelectedItem(name);
        }
    }
}
