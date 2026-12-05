package view;

import interface_adapter.bucket_list.BucketListController;
import interface_adapter.bucket_list.BucketListViewModel;
import interface_adapter.bucket_list.SavedDish;
import interface_adapter.discover_dishes.DiscoverDishesController;
import interface_adapter.discover_dishes.DiscoverDishesState;
import interface_adapter.discover_dishes.DiscoverDishesViewModel;
import interface_adapter.discover_dishes.DiscoverDishesViewModelListener;
import interface_adapter.discover_dishes.DishCardData;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/* The View when user discover dishes*/
/** Provides the country and dish-name search controls, paged results and access to saved dishes. */
public class DiscoverDishesView extends JPanel implements DiscoverDishesViewModelListener {

    private final DiscoverDishesViewModel discoverDishesViewModel;
    private final JPanel header = new JPanel(new BorderLayout(0, 4));
    private final JPanel footer = new JPanel(new BorderLayout());
    private final JPanel navigation = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
    private final JTextField dishInputField =
            new JTextField(12) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getDocument().getLength() == 0) {
                        g.setColor(getDisabledTextColor());
                        g.drawString(
                                DiscoverDishesViewModel.DISH_HINT,
                                getInsets().left,
                                getBaseline(getWidth(), getHeight()));
                    }
                }
            };
    private DiscoverDishesController discoverDishesController = null;

    private final JButton prevPage;
    private final JTextField currPage = new JTextField("1", 2); // "1" since default is first page
    private final JButton nextPage;
    private final JButton apply;
    private final JButton viewMyBucketList;
    private final JButton viewRestaurants;
    private final JButton selectCountry;
    private final JButton search;
    private final JList<String> countryList;
    private final List<String> countryCodes;

    private final Map<String, String> countryNamesByCode;
    private String shownDishCountryCode = null;
    private final BucketListController bucketList;
    private final BucketListViewModel bucketModel;
    private String userId;

    /**
     * Builds the search form, page controls and bucket-list actions and subscribes to discovery
     * events.
     *
     * @param discoverDishesViewModel model that delivers Discover screen updates
     * @param countryNamesByCode display names indexed by ISO alpha-3 code
     * @param bucketList entry point for saved-dish operations
     * @param bucketModel model holding saved cards and star states
     */
    public DiscoverDishesView(
            DiscoverDishesViewModel discoverDishesViewModel,
            Map<String, String> countryNamesByCode,
            BucketListController bucketList,
            BucketListViewModel bucketModel) {
        this.bucketModel = bucketModel;
        this.bucketList = bucketList;
        this.countryNamesByCode = countryNamesByCode;
        this.discoverDishesViewModel = discoverDishesViewModel;
        discoverDishesViewModel.addListener(this);

        final JLabel title = new JLabel(DiscoverDishesViewModel.TITLE_LABEL, SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        header.add(title, BorderLayout.NORTH);

        // ----------------------------------------------------------------------------------
        // Creates the search panel
        final JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JLabel dishLabel = new JLabel(DiscoverDishesViewModel.DISH_INPUT_LABEL);
        dishLabel.setLabelFor(dishInputField);
        selectCountry = new JButton(DiscoverDishesViewModel.COUNTRY_LABEL);
        Dimension dimension = new Dimension(170, 30);
        selectCountry.setPreferredSize(dimension);
        selectCountry.setMaximumSize(dimension);
        selectCountry.setMinimumSize(dimension);
        search = new JButton(DiscoverDishesViewModel.SEARCH_BUTTON_LABEL);
        dishInputField.addActionListener(event -> search.doClick(0));
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke("ENTER"), "search");
        getActionMap()
                .put(
                        "search",
                        new AbstractAction() {
                            @Override
                            public void actionPerformed(ActionEvent event) {
                                search.doClick(0);
                            }
                        });

        // create the pop menu for countries
        final JPopupMenu popupCountries = new JPopupMenu();
        countryCodes = List.copyOf(countryNamesByCode.keySet());
        countryList =
                new JList<>(
                        countryCodes.stream().map(countryNamesByCode::get).toArray(String[]::new));

        countryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(countryList);
        scrollPane.setPreferredSize(new Dimension(250, 300));
        popupCountries.add(scrollPane);

        // add the pop menu into selectCountry
        selectCountry.addActionListener(
                new ActionListener() {
                    /**
                     * Opens the country picker beneath its button.
                     *
                     * @param evt button or text-field action event
                     */
                    public void actionPerformed(ActionEvent evt) {
                        popupCountries.show(selectCountry, 0, selectCountry.getHeight());
                    }
                });

        // let the countryList being selectable
        countryList.addListSelectionListener(
                new ListSelectionListener() {
                    /**
                     * Uses the selected country's code as the search target and clears the
                     * dish-name input.
                     *
                     * @param e country list selection event
                     */
                    @Override
                    public void valueChanged(ListSelectionEvent e) {
                        int index = countryList.getSelectedIndex();
                        if (index >= 0 && !e.getValueIsAdjusting()) {
                            // update current state
                            DiscoverDishesState currentState = discoverDishesViewModel.getState();
                            currentState.setSearchTarget(countryCodes.get(index));
                            currentState.setSearchByDish(false);
                            discoverDishesViewModel.setState(currentState);
                            selectCountry.setText(countryList.getSelectedValue());
                            popupCountries.setVisible(false);
                            // reset dishInputField
                            dishInputField.setText("");
                        }
                    }
                });

        search.addActionListener(
                new ActionListener() {
                    /**
                     * Applies the current search inputs and requests matching recipes.
                     *
                     * @param evt button or text-field action event
                     */
                    public void actionPerformed(ActionEvent evt) {
                        String dishName = dishInputField.getText().strip();
                        if (!dishName.isEmpty() || countryList.isSelectionEmpty()) {
                            countryList.clearSelection();
                            selectCountry.setText(DiscoverDishesViewModel.COUNTRY_LABEL);
                            DiscoverDishesState currentState = discoverDishesViewModel.getState();
                            currentState.setSearchTarget(dishName);
                            currentState.setSearchByDish(!dishName.isEmpty());
                            discoverDishesViewModel.setState(currentState);
                        }

                        DiscoverDishesState currentState = discoverDishesViewModel.getState();
                        // delete previous panels
                        for (int i = 0; i < 6; i++) {
                            if (currentState.getCurrentDish()[i] != null) {
                                DiscoverDishesView.this.remove(currentState.getCurrentDish()[i]);
                            }
                        }
                        shownDishCountryCode = null;

                        discoverDishesController.execute(
                                currentState.getSearchTarget(),
                                currentState.getSearchByDish(),
                                currentState.getPage());
                    }
                });

        JLabel countryLabel = new JLabel(DiscoverDishesViewModel.COUNTRY_FIELD_LABEL);
        countryLabel.setLabelFor(selectCountry);
        searchPanel.add(countryLabel);
        searchPanel.add(selectCountry);
        searchPanel.add(dishLabel);
        searchPanel.add(dishInputField);
        searchPanel.add(search);
        header.add(searchPanel, BorderLayout.CENTER);

        // ----------------------------------------------------------------------------------
        // Create pagination panel
        final JPanel paginationPanel = new JPanel();
        prevPage = new JButton(DiscoverDishesViewModel.PREV_PAGE_LABEL);
        paginationPanel.add(prevPage);
        paginationPanel.add(currPage);
        nextPage = new JButton(DiscoverDishesViewModel.NEXT_PAGE_LABEL);
        paginationPanel.add(nextPage);
        apply = new JButton(DiscoverDishesViewModel.APPLY_LABEL);
        paginationPanel.add(apply);
        footer.add(paginationPanel, BorderLayout.NORTH);

        apply.addActionListener(
                new ActionListener() {
                    /**
                     * Requests the currently selected results page.
                     *
                     * @param evt button or text-field action event
                     */
                    public void actionPerformed(ActionEvent evt) {

                        DiscoverDishesState currentState = discoverDishesViewModel.getState();
                        // delete previous panels
                        for (int i = 0; i < 6; i++) {
                            if (currentState.getCurrentDish()[i] != null) {
                                DiscoverDishesView.this.remove(currentState.getCurrentDish()[i]);
                            }
                        }
                        shownDishCountryCode = null;

                        discoverDishesController.execute(
                                currentState.getSearchTarget(),
                                currentState.getSearchByDish(),
                                currentState.getPage());
                    }
                });

        prevPage.addActionListener(
                new ActionListener() {
                    /**
                     * Moves the page selector back when a previous page exists.
                     *
                     * @param evt button or text-field action event
                     */
                    public void actionPerformed(ActionEvent evt) {
                        DiscoverDishesState currentState = discoverDishesViewModel.getState();
                        if (currentState.getPage() > 1) {
                            int newPage = currentState.getPage() - 1;
                            currPage.setText(String.valueOf(newPage));
                            currentState.setPage(newPage);
                            discoverDishesViewModel.setState(currentState);

                            for (int i = 0; i < 6; i++) {
                                if (currentState.getCurrentDish()[i] != null) {
                                    DiscoverDishesView.this.remove(
                                            currentState.getCurrentDish()[i]);
                                }
                            }
                            shownDishCountryCode = null;

                            //                            // everytime press prevPage, the system
                            // will automatically search for dish
                            //                            discoverDishesController.execute(
                            //                                    currentState.getSearchTarget(),
                            //                                    currentState.getSearchByDish(),
                            //                                    currentState.getPage());

                        }
                    }
                });
        nextPage.addActionListener(
                new ActionListener() {
                    /**
                     * Advances the page selector to the next page.
                     *
                     * @param evt button or text-field action event
                     */
                    public void actionPerformed(ActionEvent evt) {
                        DiscoverDishesState currentState = discoverDishesViewModel.getState();
                        int newPage = currentState.getPage() + 1;
                        currPage.setText(String.valueOf(newPage));
                        currentState.setPage(newPage);
                        discoverDishesViewModel.setState(currentState);

                        for (int i = 0; i < 6; i++) {
                            if (currentState.getCurrentDish()[i] != null) {
                                DiscoverDishesView.this.remove(currentState.getCurrentDish()[i]);
                            }
                        }
                        shownDishCountryCode = null;

                        //                        // everytime press nextpage, the system will
                        // automatically search for dish
                        //                        discoverDishesController.execute(
                        //                                currentState.getSearchTarget(),
                        //                                currentState.getSearchByDish(),
                        //                                currentState.getPage());
                    }
                });

        ((AbstractDocument) currPage.getDocument())
                .setDocumentFilter(
                        new DocumentFilter() {

                            /**
                             * Validates the proposed page text and updates the selected page for
                             * accepted edits.
                             *
                             * @param fb document filter bypass used to apply accepted edits
                             * @param offset zero-based character offset of the edit
                             * @param length number of characters affected by the edit
                             * @param text text to insert
                             * @param attrs attributes for inserted text
                             * @throws BadLocationException if the edit refers to an invalid
                             *     document position
                             */
                            @Override
                            public void replace(
                                    FilterBypass fb,
                                    int offset,
                                    int length,
                                    String text,
                                    AttributeSet attrs)
                                    throws BadLocationException {

                                String current =
                                        fb.getDocument().getText(0, fb.getDocument().getLength());

                                String next =
                                        current.substring(0, offset)
                                                + (text == null ? "" : text)
                                                + current.substring(offset + length);

                                DiscoverDishesState currentState =
                                        discoverDishesViewModel.getState();
                                if (next.matches("[1-9][0-9]*")) {
                                    super.replace(fb, offset, length, text, attrs);

                                    currentState.setPage(Integer.parseInt(next));
                                    discoverDishesViewModel.setState(currentState);

                                    for (int i = 0; i < 6; i++) {
                                        if (currentState.getCurrentDish()[i] != null) {
                                            DiscoverDishesView.this.remove(
                                                    currentState.getCurrentDish()[i]);
                                        }
                                    }
                                    shownDishCountryCode = null;

                                    //                            // everytime set page, the system
                                    // will automatically search for dish
                                    //                            discoverDishesController.execute(
                                    //
                                    // currentState.getSearchTarget(),
                                    //
                                    // currentState.getSearchByDish(),
                                    //                                    currentState.getPage());

                                } else {
                                    fb.replace(
                                            0,
                                            fb.getDocument().getLength(),
                                            String.valueOf(currentState.getPage()),
                                            attrs);
                                }
                            }

                            /**
                             * Applies page-number validation to inserted text.
                             *
                             * @param fb document filter bypass used to apply accepted edits
                             * @param offset zero-based character offset of the edit
                             * @param text text to insert
                             * @param attrs attributes for inserted text
                             * @throws BadLocationException if the edit refers to an invalid
                             *     document position
                             */
                            @Override
                            public void insertString(
                                    FilterBypass fb, int offset, String text, AttributeSet attrs)
                                    throws BadLocationException {
                                replace(fb, offset, 0, text, attrs);
                            }

                            /**
                             * Applies page-number validation to a deletion.
                             *
                             * @param fb document filter bypass used to apply accepted edits
                             * @param offset zero-based character offset of the edit
                             * @param length number of characters affected by the edit
                             * @throws BadLocationException if the edit refers to an invalid
                             *     document position
                             */
                            @Override
                            public void remove(FilterBypass fb, int offset, int length)
                                    throws BadLocationException {
                                replace(fb, offset, length, "", null);
                            }
                        });

        viewMyBucketList = new JButton(DiscoverDishesViewModel.BUCKET_LIST_LABEL);
        viewMyBucketList.addActionListener(event -> openBucketList());
        navigation.add(viewMyBucketList);
        viewRestaurants = new JButton(DiscoverDishesViewModel.NEARBY_RESTAURANT_LABEL);
        navigation.add(viewRestaurants);
        footer.add(navigation, BorderLayout.SOUTH);

        // CreateLayout
        this.setLayout(null);
        this.setPreferredSize(new Dimension(900, 600));
        this.add(header);
        this.add(footer);
    }

    /** Keeps the header and footer aligned with the window around the results. */
    @Override
    public void doLayout() {
        super.doLayout();
        header.setBounds(0, 0, getWidth(), header.getPreferredSize().height);
        int footerHeight = footer.getPreferredSize().height;
        footer.setBounds(0, getHeight() - footerHeight, getWidth(), footerHeight);
    }

    /** Starts a fresh search with the country picker empty. */
    public void resetSearch() {
        resetSearch(null);
    }

    /**
     * Clears the previous search and selects the map country when it is available in the picker.
     *
     * @param countryCode the selected ISO code, or null to leave the picker empty
     */
    public void resetSearch(String countryCode) {
        for (JPanel result : discoverDishesViewModel.getState().getCurrentDish()) {
            if (result != null) {
                remove(result);
            }
        }
        DiscoverDishesState initial = new DiscoverDishesState();
        discoverDishesViewModel.setState(initial);
        countryList.clearSelection();
        selectCountry.setText(DiscoverDishesViewModel.COUNTRY_LABEL);
        currPage.setText(String.valueOf(initial.getPage()));
        shownDishCountryCode = null;
        if (countryCode != null) {
            countryList.setSelectedIndex(countryCodes.indexOf(countryCode));
        }
        dishInputField.setText("");
        revalidate();
        repaint();
    }

    /**
     * The same Discover screen is reused after another user logs in.
     *
     * @param userId stable ID of the passport owner
     */
    @Override
    public void openForUser(String userId) {
        this.userId = userId;
        refreshStars();
    }

    /** Synchronizes recipe-card stars with the active user's bucket list. */
    private void refreshStars() {
        List<DishCardPanel> cards = new ArrayList<>();
        for (Component component : getComponents()) {
            if (component instanceof DishCardPanel) {
                cards.add((DishCardPanel) component);
            }
        }
        refreshStars(cards);
    }

    /**
     * Synchronizes recipe-card stars with the active user's bucket list.
     *
     * @param cards visible recipe cards whose stars need updating
     */
    private void refreshStars(List<DishCardPanel> cards) {
        if (cards.isEmpty()) {
            return;
        }
        bucketList.loadSavedStatuses(
                userId, cards.stream().map(DishCardPanel::getDish).collect(Collectors.toList()));
        List<Boolean> saved = bucketModel.getSavedStatuses();
        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).setSaved(saved.get(i));
        }
    }

    /** Loads the active user's saved dishes and opens their list dialog. */
    private void openBucketList() {
        try {
            bucketList.loadItems(userId);
            List<SavedDish> items = bucketModel.getItems();
            BucketListDialog dialog =
                    new BucketListDialog(
                            SwingUtilities.getWindowAncestor(this),
                            userId,
                            bucketList,
                            countryNamesByCode,
                            items,
                            this::refreshStars);
            dialog.setVisible(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not open your bucket list.",
                    "Bucket List",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Delivers a matching recipe for the indicated result slot.
     *
     * @param dish recipe associated with this operation
     * @param dishIndex zero-based card position within the results page
     */
    @Override
    public void stateChanged(DishCardData dish, int dishIndex) {
        if (dishIndex == 0) {
            shownDishCountryCode = dish.countryCode;
        }
        String country = countryNamesByCode.getOrDefault(dish.countryCode, dish.countryCode);
        DishCardPanel card =
                new DishCardPanel(
                        dish,
                        country,
                        false,
                        saved -> {
                            bucketList.setSaved(userId, dish, saved);
                            refreshStars();
                        });
        refreshStars(List.of(card));
        int column = dishIndex / 2;
        int row = dishIndex % 2;
        card.setBounds(22 + column * 292, 100 + row * 200, 270, 180);
        discoverDishesViewModel.getState().setCurrentDish(dishIndex, card);
        add(card);
        revalidate();
        repaint();
    }

    /**
     * Reports that the search returned no matching dishes.
     *
     * @param info feedback text from the search use case
     */
    @Override
    public void stateChanged(String info) {
        JOptionPane.showMessageDialog(
                this, info, "Dish Not Found", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Reports the available page count after an out-of-range request.
     *
     * @param info feedback text from the search use case
     * @param pages total number of available results pages
     */
    @Override
    public void stateChanged(String info, int pages) {
        JPanel outOfScopePanel = new JPanel();
        outOfScopePanel.setBounds(20, 100, 300, 50); // location that the message shown
        JLabel outOfScopeLabel = new JLabel(info + pages);
        outOfScopeLabel.setBounds(40, 100, 300, 50);
        outOfScopePanel.add(outOfScopeLabel);

        DiscoverDishesState currState = discoverDishesViewModel.getState();
        currState.setCurrentDish(0, outOfScopePanel);

        discoverDishesViewModel.setState(currState);
        this.add(outOfScopePanel);
        this.revalidate();
        this.repaint();
    }

    /**
     * Displays a dish search error to the user.
     *
     * @param message message describing the failure
     */
    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Connects the search controls to the dish search use case.
     *
     * @param discoverDishesController controller that handles recipe searches
     */
    public void setDiscoverDishesController(DiscoverDishesController discoverDishesController) {
        this.discoverDishesController = discoverDishesController;
    }

    /**
     * Adds the Back button at the end of the navigation row.
     *
     * @param onClick navigation action invoked by the button
     */
    public void addBackToProfileButton(Runnable onClick) {
        JButton backButton = new JButton(DiscoverDishesViewModel.BACK_LABEL);
        backButton.addActionListener(evt -> onClick.run());
        navigation.add(backButton);
    }

    /**
     * Sets what happens when Find Restaurants Nearby is clicked. The action receives the country
     * code to preselect: the selected country, or, after a dish-name search, the country of the
     * first dish shown. It is null if no country is known.
     *
     * @param onClick the action to run
     */
    public void setOnFindRestaurants(Consumer<String> onClick) {
        viewRestaurants.addActionListener(
                evt -> {
                    final DiscoverDishesState state = discoverDishesViewModel.getState();
                    final String code =
                            state.getSearchByDish()
                                    ? shownDishCountryCode
                                    : state.getSearchTarget();
                    // only pass codes that Find Restaurants has in its dropdown
                    onClick.accept(countryNamesByCode.containsKey(code) ? code : null);
                });
    }
}
