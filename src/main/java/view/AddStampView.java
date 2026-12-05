package view;

import entities.PlaceType;
import interface_adapter.add_stamp.AddStampState;
import interface_adapter.add_stamp.AddStampViewModel;
import interface_adapter.add_stamp.AddStampViewModelListener;
import interface_adapter.add_stamp.DishSuggestion;
import interface_adapter.add_stamp.SearchDishController;
import interface_adapter.add_stamp.StampDishController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * The Add Stamp screen: search for a dish (or enter one manually), fill in the details, and save it
 * as a stamp in the user's passport.
 */
public class AddStampView extends JPanel implements AddStampViewModelListener {
    private static final Color ERROR_COLOUR = new Color(180, 30, 30);
    private static final Color SUCCESS_COLOUR = new Color(20, 120, 40);
    private static final Color HINT_COLOUR = Color.GRAY;
    // Every box in the Stamp details section is this wide, so they all line up.
    private static final int FIELD_WIDTH = 280;

    private final AddStampViewModel viewModel;
    private final SearchDishController searchController;
    private final StampDishController stampController;

    private final JTextField searchField = new HintTextField(AddStampViewModel.SEARCH_HINT, 24);
    private final JButton searchButton = new JButton(AddStampViewModel.SEARCH_BUTTON_LABEL);
    private final DefaultListModel<String> suggestionListModel = new DefaultListModel<>();
    private final JList<String> suggestionList = new JList<>(suggestionListModel);

    private final JCheckBox manualCheckBox = new JCheckBox(AddStampViewModel.MANUAL_LABEL);
    private final JTextField dishNameField =
            new HintTextField(AddStampViewModel.DISH_NAME_HINT, 20);
    private final JComboBox<String> countryBox = new JComboBox<>();
    // ISO codes in the same order as the names in countryBox, so the selected index gives the code.
    private final List<String> countryCodes = new ArrayList<>();

    private final JTextField dateField = new JTextField(10);
    private final JComboBox<PlaceType> placeBox = new JComboBox<>(PlaceType.values());
    private final JLabel restaurantLabel = new JLabel(AddStampViewModel.RESTAURANT_LABEL);
    private final JTextField restaurantField =
            new HintTextField(AddStampViewModel.RESTAURANT_HINT, 20);
    private final StarRating ratingStars = new StarRating(5);
    private final JTextArea notesArea = new JTextArea(3, 20);

    private final JButton saveButton = new JButton(AddStampViewModel.SAVE_BUTTON_LABEL);
    private final JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel summaryLabel = new JLabel(" ");

    // Waits until the user stops typing for 300 ms before searching, so we don't call the API on
    // every key.
    private final Timer searchTimer = new Timer(300, e -> runLiveSearch());
    // True while a search is running in the background.
    private boolean searching;
    // The newest query typed while a search was running; it runs once that search finishes.
    private String pendingQuery;
    // The query being searched right now, or null if none.
    private String runningQuery;

    /**
     * Builds the screen and connects it to its view model and controllers.
     *
     * @param viewModel the Add Stamp view model
     * @param searchController sends searches to the Search Dish use case
     * @param stampController sends stamps to the Stamp Dish use case
     */
    public AddStampView(
            AddStampViewModel viewModel,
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
     * Adds a "Back" button next to Save Stamp at the bottom of the screen. If the form has unsaved
     * input, asks the user to confirm before leaving.
     *
     * @param onBack what to run when the user leaves the screen
     */
    public void addBackToHomeButton(Runnable onBack) {
        JButton back = new JButton(AddStampViewModel.BACK_BUTTON_LABEL);
        back.addActionListener(
                e -> {
                    if (hasUnsavedInput() && !confirmLeave()) {
                        return;
                    }
                    onBack.run();
                });
        buttonRow.add(back);
    }

    private void buildLayout() {
        // Title, with the passport summary under it (like Profile's title and username).
        JLabel title = new JLabel(AddStampViewModel.TITLE_LABEL);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JPanel titlePanel = column();
        titlePanel.add(centred(title));
        titlePanel.add(centred(summaryLabel));

        // Find your dish: search bar, results list, Enter manually.
        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        suggestionList.setVisibleRowCount(6);
        JScrollPane listScroll = new JScrollPane(suggestionList);
        listScroll.setPreferredSize(new Dimension(380, 110));

        JPanel findSection = column();
        findSection.add(Sections.header(AddStampViewModel.FIND_SECTION_LABEL));
        findSection.add(Box.createVerticalStrut(6));
        findSection.add(centred(row(searchField, searchButton)));
        findSection.add(centred(listScroll));
        findSection.add(centred(manualCheckBox));

        // Stamp details: labels right-aligned in one column, boxes in the next.
        dateField.setText(LocalDate.now().toString());
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        final JScrollPane notesScroll = new JScrollPane(notesArea);
        countryBox.setRenderer(new HintRenderer(AddStampViewModel.COUNTRY_HINT));
        placeBox.setRenderer(new PlaceRenderer());

        JPanel form = new JPanel(new GridBagLayout());
        int formRow = 0;
        addFormRow(
                form,
                formRow++,
                new JLabel(AddStampViewModel.DISH_NAME_LABEL),
                fixedWidth(dishNameField));
        addFormRow(
                form,
                formRow++,
                new JLabel(AddStampViewModel.COUNTRY_LABEL),
                fixedWidth(countryBox));
        addFormRow(
                form, formRow++, new JLabel(AddStampViewModel.DATE_LABEL), fixedWidth(dateField));
        addFormRow(
                form, formRow++, new JLabel(AddStampViewModel.PLACE_LABEL), fixedWidth(placeBox));
        addFormRow(form, formRow++, restaurantLabel, fixedWidth(restaurantField));
        addFormRow(form, formRow++, new JLabel(AddStampViewModel.RATING_LABEL), ratingStars);
        notesScroll.setPreferredSize(new Dimension(FIELD_WIDTH, 70));
        addFormRow(form, formRow, new JLabel(AddStampViewModel.NOTES_LABEL), notesScroll);

        JPanel formWrapper = new JPanel();
        formWrapper.add(form);

        JPanel detailsSection = column();
        detailsSection.add(Sections.header(AddStampViewModel.DETAILS_SECTION_LABEL));
        detailsSection.add(Box.createVerticalStrut(4));
        detailsSection.add(Sections.noStretch(formWrapper));

        // Message, then the buttons side by side at the bottom.
        buttonRow.add(saveButton);

        JPanel content = column();
        content.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        content.add(Sections.noStretch(titlePanel));
        content.add(Box.createVerticalStrut(10));
        content.add(Sections.noStretch(findSection));
        content.add(Box.createVerticalStrut(10));
        content.add(Sections.noStretch(detailsSection));
        content.add(Box.createVerticalStrut(6));
        content.add(centred(statusLabel));
        content.add(Box.createVerticalStrut(4));
        content.add(Sections.noStretch(buttonRow));

        // Keep the column at its natural width, centred at the top of the screen.
        final JPanel centrer = new JPanel(new GridBagLayout());
        GridBagConstraints centreConstraints = new GridBagConstraints();
        centreConstraints.anchor = GridBagConstraints.NORTH;
        centreConstraints.weightx = 1;
        centreConstraints.weighty = 1;
        centrer.add(content, centreConstraints);

        JScrollPane scroll = new JScrollPane(centrer);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
    }

    /** Adds one label and box to the form, with the label right-aligned next to the box. */
    private static void addFormRow(JPanel form, int row, JLabel label, JComponent field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor =
                field instanceof JScrollPane
                        ? GridBagConstraints.FIRST_LINE_END
                        : GridBagConstraints.LINE_END;
        labelConstraints.insets = new Insets(5, 5, 5, 8);
        form.add(label, labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.anchor = GridBagConstraints.LINE_START;
        fieldConstraints.insets = new Insets(5, 0, 5, 5);
        form.add(field, fieldConstraints);
    }

    /** Sets a box to the shared form width, keeping its normal height. */
    private static JComponent fixedWidth(JComponent field) {
        if (field instanceof JTextField) {
            // A text field's column count overrides its preferred width, so turn it off.
            ((JTextField) field).setColumns(0);
        }
        field.setPreferredSize(new Dimension(FIELD_WIDTH, field.getPreferredSize().height));
        return field;
    }

    /** Makes a panel that stacks its contents top to bottom. */
    private static JPanel column() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    /** Wraps a component so it sits in the middle of its row. */
    private static JPanel centred(JComponent component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 3));
        panel.add(component);
        return Sections.noStretch(panel);
    }

    /** Puts components side by side in one row. */
    private static JPanel row(JComponent... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        for (JComponent component : components) {
            panel.add(component);
        }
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
     * Runs a search in the background so the screen doesn't freeze while TheMealDB answers. Only
     * one search runs at a time: if the user keeps typing, the newest query waits and runs next, so
     * old results can never replace newer ones.
     */
    private void startSearch(String query) {
        if (searching) {
            // Keep only the newest query. If it's the one already running, nothing more is needed.
            pendingQuery = query.equals(runningQuery) ? null : query;
            return;
        }
        searching = true;
        runningQuery = query;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                searchController.search(query);
                return null;
            }

            @Override
            protected void done() {
                searching = false;
                runningQuery = null;
                String boxText = searchField.getText().trim();
                if (pendingQuery != null) {
                    String next = pendingQuery;
                    pendingQuery = null;
                    startSearch(next);
                } else if (boxText.length() < 2 && !boxText.equals(query)) {
                    // The box was cleared while this search ran (e.g. after a save), so its results
                    // are out of date.
                    viewModel.getState().setSuggestions(new ArrayList<>());
                    viewModel.notifyStateChanged();
                }
                try {
                    get();
                } catch (InterruptedException | ExecutionException ex) {
                    showError("Something went wrong with the search. Please try again.");
                }
            }
        }.execute();
    }

    /**
     * Enter or Search: search right away, and cancel the live-search timer so it doesn't search a
     * second time.
     */
    private void searchNow() {
        searchTimer.stop();
        startSearch(searchField.getText().trim());
    }

    private void addListeners() {
        searchButton.addActionListener(e -> searchNow());
        searchField.addActionListener(e -> searchNow());

        searchTimer.setRepeats(false);
        searchField
                .getDocument()
                .addDocumentListener(
                        new DocumentListener() {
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
                                // Only fires for style changes, which a plain text field doesn't
                                // have.
                            }
                        });

        manualCheckBox.addActionListener(
                e -> {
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
        if (placeBox.getSelectedItem() == PlaceType.RESTAURANT) {
            restaurantName = restaurantField.getText();
        } else {
            restaurantName = "";
        }

        stampController.stamp(
                state.getUserId(),
                dishId,
                dishName,
                country,
                category,
                thumbnailUrl,
                dateField.getText(),
                (PlaceType) placeBox.getSelectedItem(),
                ratingStars.getValue(),
                notesArea.getText(),
                restaurantName);
    }

    @Override
    public void stateChanged() {
        // The search presenter calls this from the background thread; Swing must only be touched on
        // its own thread.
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
            // addItem picks the first country automatically; start with none picked so the hint
            // shows.
            countryBox.setSelectedIndex(-1);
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

    /**
     * Turns fields on or off depending on manual mode and the selected dish, and shows Restaurant
     * Name only for restaurants.
     */
    private void updateEnabledFields() {
        boolean manual = manualCheckBox.isSelected();
        DishSuggestion selected = getSelectedSuggestion();

        suggestionList.setEnabled(!manual);
        dishNameField.setEnabled(manual);
        countryBox.setEnabled(manual || (selected != null && selected.getCountryCode() == null));

        boolean restaurant = placeBox.getSelectedItem() == PlaceType.RESTAURANT;
        restaurantLabel.setVisible(restaurant);
        restaurantField.setVisible(restaurant);
        revalidate();
        repaint();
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
        countryBox.setSelectedIndex(-1);
        suggestionList.clearSelection();
        manualCheckBox.setSelected(false);
        viewModel.getState().setManualMode(false);
        dishNameField.setText("");
        dateField.setText(LocalDate.now().toString());
        placeBox.setSelectedItem(PlaceType.HOME);
        ratingStars.setValue(5);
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
        int choice =
                JOptionPane.showOptionDialog(
                        this,
                        "Leave without saving? Your stamp won't be saved.",
                        "Unsaved stamp",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        options,
                        options[1]);
        return choice == 0;
    }

    /** A text field that shows grey hint text while it is empty. */
    private static class HintTextField extends JTextField {
        private final String hint;

        HintTextField(String hint, int columns) {
            super(columns);
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!getText().isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            g2.setColor(HINT_COLOUR);
            Insets insets = getInsets();
            FontMetrics metrics = g2.getFontMetrics();
            int y =
                    insets.top
                            + (getHeight() - insets.top - insets.bottom - metrics.getHeight()) / 2
                            + metrics.getAscent();
            g2.drawString(hint, insets.left, y);
            g2.dispose();
        }
    }

    /** Shows grey hint text in a dropdown while nothing is picked. */
    private static class HintRenderer extends DefaultListCellRenderer {
        private final String hint;

        HintRenderer(String hint) {
            this.hint = hint;
        }

        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value == null) {
                setText(hint);
                setForeground(HINT_COLOUR);
            }
            return this;
        }
    }

    /** Shows places as "Home", "Restaurant", ... instead of the enum's HOME, RESTAURANT, ... */
    private static class PlaceRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof PlaceType) {
                String name = ((PlaceType) value).name();
                setText(name.charAt(0) + name.substring(1).toLowerCase());
            }
            return this;
        }
    }

    /**
     * Five clickable stars and an "x / 5" label. Clicking a star fills it and every star before it.
     */
    private static class StarRating extends JPanel {
        private static final Color FILLED = new Color(230, 150, 40);
        private static final Color EMPTY = new Color(200, 200, 200);
        private static final int MAX = 5;

        private final JLabel[] stars = new JLabel[MAX];
        private final JLabel valueLabel = new JLabel();
        private int value;

        StarRating(int startValue) {
            super(new FlowLayout(FlowLayout.LEFT, 2, 0));
            for (int i = 0; i < MAX; i++) {
                int starValue = i + 1;
                JLabel star = new JLabel("\u2605"); // black star
                star.setFont(star.getFont().deriveFont(24f));
                star.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                star.addMouseListener(
                        new MouseAdapter() {
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                setValue(starValue);
                            }
                        });
                stars[i] = star;
                add(star);
            }
            add(Box.createHorizontalStrut(6));
            add(valueLabel);
            setValue(startValue);
        }

        int getValue() {
            return value;
        }

        void setValue(int value) {
            this.value = value;
            for (int i = 0; i < MAX; i++) {
                stars[i].setForeground(i < value ? FILLED : EMPTY);
            }
            valueLabel.setText(value + " / " + MAX);
        }
    }
}
