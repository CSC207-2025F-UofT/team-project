package view;

import entities.PlaceType;
import interface_adapter.add_stamp.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * The Add Stamp screen: search for a dish (or enter one manually), fill in the
 * details, and save it as a stamp in the user's passport.
 */
public class AddStampView extends JPanel implements AddStampViewModelListener {
    private static final Color ERROR_COLOUR = new Color(180, 30, 30);
    private static final Color SUCCESS_COLOUR = new Color(20, 120, 40);

    private final AddStampViewModel viewModel;
    private final SearchDishController searchController;
    private final StampDishController stampController;

    private final JTextField searchField = new JTextField(20);
    private final JButton searchButton = new JButton(AddStampViewModel.SEARCH_BUTTON_LABEL);
    private final DefaultListModel<String> suggestionListModel = new DefaultListModel<>();
    private final JList<String> suggestionList = new JList<>(suggestionListModel);

    private final JCheckBox manualCheckBox = new JCheckBox(AddStampViewModel.MANUAL_LABEL);
    private final JTextField dishNameField = new JTextField(20);
    private final JComboBox<String> countryBox = new JComboBox<>();
    // ISO codes in the same order as the names in countryBox, so the selected index gives the code.
    private final List<String> countryCodes = new ArrayList<>();

    private final JTextField dateField = new JTextField(10);
    private final JComboBox<PlaceType> placeBox = new JComboBox<>(PlaceType.values());
    private final JSpinner ratingSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 5, 1));
    private final JTextArea notesArea = new JTextArea(3, 20);
    private final JTextField restaurantField = new JTextField(20);

    private final JButton saveButton = new JButton(AddStampViewModel.SAVE_BUTTON_LABEL);
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel summaryLabel = new JLabel(" ");

    // Waits until the user stops typing for 300 ms before searching, so we don't call the API on every key.
    private final Timer searchTimer = new Timer(300, e -> runLiveSearch());
    // True while a search is running in the background.
    private boolean searching;
    // The newest query typed while a search was running; it runs once that search finishes.
    private String pendingQuery;

    /**
     * Builds the screen and connects it to its view model and controllers.
     *
     * @param viewModel the Add Stamp view model
     * @param searchController sends searches to the Search Dish use case
     * @param stampController sends stamps to the Stamp Dish use case
     */
    public AddStampView(AddStampViewModel viewModel,
                        SearchDishController searchController,
                        StampDishController stampController) {
        this.viewModel = viewModel;
        this.searchController = searchController;
        this.stampController = stampController;
        viewModel.addListener(this);

        buildLayout();
        addListeners();

        stateChanged();
    }

    /**
     * Adds a "Back to Home" button at the top of the screen. If the form has
     * unsaved input, asks the user to confirm before leaving.
     *
     * @param onBack what to run when the user leaves the screen
     */
    public void addBackToHomeButton(Runnable onBack) {
        JButton back = new JButton("Back to Home");
        back.addActionListener(e -> {
            if (hasUnsavedInput() && !confirmLeave()) {
                return;
            }
            onBack.run();
        });
        add(row(back), 0);
    }

    private void buildLayout() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel(AddStampViewModel.TITLE_LABEL);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(row(title));

        add(row(searchField, searchButton));

        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        suggestionList.setVisibleRowCount(6);
        JScrollPane listScroll = new JScrollPane(suggestionList);
        listScroll.setPreferredSize(new Dimension(380, 120));
        add(row(listScroll));

        add(row(manualCheckBox));
        add(row(new JLabel(AddStampViewModel.DISH_NAME_LABEL), dishNameField));
        countryBox.setPreferredSize(new Dimension(220, countryBox.getPreferredSize().height));
        add(row(new JLabel(AddStampViewModel.COUNTRY_LABEL), countryBox));

        dateField.setText(LocalDate.now().toString());
        add(row(new JLabel(AddStampViewModel.DATE_LABEL), dateField));
        add(row(new JLabel(AddStampViewModel.PLACE_LABEL), placeBox));
        add(row(new JLabel(AddStampViewModel.RESTAURANT_LABEL), restaurantField));
        add(row(new JLabel(AddStampViewModel.RATING_LABEL), ratingSpinner));
        notesArea.setLineWrap(true);
        add(row(new JLabel(AddStampViewModel.NOTES_LABEL), new JScrollPane(notesArea)));

        add(row(saveButton));
        add(row(statusLabel));
        add(row(summaryLabel));
    }

    /** Puts components side by side in one left-aligned row. */
    private JPanel row(JComponent... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JComponent component : components) {
            panel.add(component);
        }
        panel.setAlignmentX(LEFT_ALIGNMENT);
        return panel;
    }

    /** Searches for what the user has typed so far, once it is at least 2 letters long. */
    private void runLiveSearch() {
        String text = searchField.getText().trim();
        if (text.length() >= 2) {
            startSearch(text);
        }
    }

    /**
     * Runs a search in the background so the screen doesn't freeze while TheMealDB answers.
     * Only one search runs at a time: if the user keeps typing, the newest query waits and runs next,
     * so old results can never replace newer ones.
     */
    private void startSearch(String query) {
        if (searching) {
            pendingQuery = query;
            return;
        }
        searching = true;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                searchController.search(query);
                return null;
            }

            @Override
            protected void done() {
                searching = false;
                try {
                    get();
                } catch (InterruptedException | ExecutionException ex) {
                    showError("Something went wrong with the search. Please try again.");
                }
                if (pendingQuery != null) {
                    String next = pendingQuery;
                    pendingQuery = null;
                    startSearch(next);
                }
            }
        }.execute();
    }
    /** Enter or Search: search right away, and cancel the live-search timer so it doesn't search a second time. */
    private void searchNow() {
        searchTimer.stop();
        startSearch(searchField.getText());
    }

    private void addListeners() {
        searchButton.addActionListener(e -> searchNow());
        searchField.addActionListener(e -> searchNow());


        searchTimer.setRepeats(false);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchTimer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchTimer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // Only fires for style changes, which a plain text field doesn't have.
            }
        });

        manualCheckBox.addActionListener(e -> {
            viewModel.getState().setManualMode(manualCheckBox.isSelected());
            updateEnabledFields();
        });
        suggestionList.addListSelectionListener(e -> updateEnabledFields());
        placeBox.addActionListener(e -> updateEnabledFields());

        saveButton.addActionListener(e -> onSave());
    }

    private void onSave() {
        AddStampState state = viewModel.getState();
        String dishId;
        String dishName;
        String country;
        String category;
        String thumbnailUrl;

        if (manualCheckBox.isSelected()) {
            dishId = null;
            dishName = dishNameField.getText();
            country = getSelectedCountryCode();
            category = null;
            thumbnailUrl = null;
        } else {
            DishSuggestion selected = getSelectedSuggestion();
            if (selected == null) {
                showError("Pick a dish from the list, or tick \"Enter manually\".");
                return;
            }
            dishId = selected.getDishId();
            dishName = selected.getDishName();
            category = selected.getCategory();
            thumbnailUrl = selected.getThumbnailUrl();
            if (selected.getCountryCode() == null) {
                country = getSelectedCountryCode();
            } else {
                country = selected.getCountryCode();
            }
        }

        String restaurantName;
        if (restaurantField.isEnabled()) {
            restaurantName = restaurantField.getText();
        } else {
            restaurantName = "";
        }

        stampController.stamp(state.getUserId(), dishId, dishName, country, category, thumbnailUrl, dateField.getText(),
                (PlaceType) placeBox.getSelectedItem(), (Integer) ratingSpinner.getValue(), notesArea.getText(),
                restaurantName);
    }

    @Override
    public void stateChanged() {
        // The search presenter calls this from the background thread; Swing must only be touched on its own thread.
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }

        AddStampState state = viewModel.getState();

        suggestionListModel.clear();
        for (DishSuggestion suggestion : state.getSuggestions()) {
            String countryText;
            if (suggestion.getCountryCode() == null) {
                countryText = "pick a country";
            } else {
                countryText = suggestion.getCountryName();
            }
            suggestionListModel.addElement(suggestion.getDishName() + " - " + countryText);
        }

        manualCheckBox.setSelected(state.isManualMode());

        Map<String, String> countries = state.getCountries();
        if (countryBox.getItemCount() != countries.size()) {
            countryBox.removeAllItems();
            countryCodes.clear();
            for (Map.Entry<String, String> entry : countries.entrySet()) {
                countryCodes.add(entry.getKey());
                countryBox.addItem(entry.getValue());
            }
        }

        if (!state.getErrorMessage().isEmpty()) {
            showError(state.getErrorMessage());
        } else if (!state.getSuccessMessage().isEmpty()) {
            statusLabel.setForeground(SUCCESS_COLOUR);
            statusLabel.setText(state.getSuccessMessage());
        } else {
            statusLabel.setText(" ");
        }

        summaryLabel.setText(state.getPassportSummary());

        if (state.isClearForm()) {
            clearForm();
            state.setClearForm(false);
        }

        updateEnabledFields();
    }

    private void showError(String message) {
        statusLabel.setForeground(ERROR_COLOUR);
        statusLabel.setText(message);
    }

    /** Turns fields on or off depending on manual mode, the selected dish, and the place. */
    private void updateEnabledFields() {
        boolean manual = manualCheckBox.isSelected();
        DishSuggestion selected = getSelectedSuggestion();

        suggestionList.setEnabled(!manual);
        dishNameField.setEnabled(manual);
        countryBox.setEnabled(manual || (selected != null && selected.getCountryCode() == null));
        restaurantField.setEnabled(placeBox.getSelectedItem() == PlaceType.RESTAURANT);
    }

    /** Returns the ISO code of the country picked in the dropdown, or null if none is picked. */
    private String getSelectedCountryCode() {
        int index = countryBox.getSelectedIndex();
        if (index < 0) {
            return null;
        }
        return countryCodes.get(index);
    }

    /** Returns the suggestion picked in the list, or null if none is picked. */
    private DishSuggestion getSelectedSuggestion() {
        int index = suggestionList.getSelectedIndex();
        List<DishSuggestion> suggestions = viewModel.getState().getSuggestions();
        if (manualCheckBox.isSelected() || index < 0 || index >= suggestions.size()) {
            return null;
        }
        return suggestions.get(index);
    }

    /** Clears the previous entry after a save or a change of user. */
    private void clearForm() {
        searchField.setText("");
        countryBox.setSelectedIndex(countryCodes.isEmpty() ? -1 : 0);
        suggestionList.clearSelection();
        manualCheckBox.setSelected(false);
        viewModel.getState().setManualMode(false);
        dishNameField.setText("");
        dateField.setText(LocalDate.now().toString());
        placeBox.setSelectedItem(PlaceType.HOME);
        ratingSpinner.setValue(5);
        notesArea.setText("");
        restaurantField.setText("");
    }

    /** True if the user has typed or picked anything that isn't a default. */
    private boolean hasUnsavedInput() {
        return !searchField.getText().isBlank()
            || !dishNameField.getText().isBlank()
            || !notesArea.getText().isBlank()
            || !restaurantField.getText().isBlank()
            || suggestionList.getSelectedIndex() >= 0
            || manualCheckBox.isSelected();
    }

    /** Asks the user whether to leave; true means Leave. */
    private boolean confirmLeave() {
        Object[] options = {"Leave", "Stay"};
        int choice = JOptionPane.showOptionDialog(this,
            "Leave without saving? Your stamp won't be saved.",
            "Unsaved stamp", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
            null, options, options[1]);
        return choice == 0;
    }
}
