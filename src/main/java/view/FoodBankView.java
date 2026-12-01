package view;

import entity.FoodItem;
import entity.NutritionTotals;

import interface_adapter.search_food.SearchFoodController;
import interface_adapter.search_food.SearchFoodViewModel;
import interface_adapter.view_food_bank.ViewFoodBankController;
import interface_adapter.view_food_bank.ViewFoodBankViewModel;

import use_case.search_food.SearchFoodOutputData.FoodData;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Swing view for the Food Bank Management feature.
 *
 * <p>Provides a unified interface for viewing, searching,
 * adding, editing, and deleting foods.
 *
 * <p>Currently integrates the View Food Bank and Search Food
 * use cases. Add Food uses the existing manual-entry view,
 * while Edit Food, Delete Food, and external API lookup
 * will be connected in future development.
 *
 * <p>The food table displays nutritional information per
 * 100 grams. Each entry retains its unique food identifier
 * in a hidden table-model column.
 *
 * <p>When no food is selected, the Add Food button is shown.
 * When a food is selected, Edit and Delete replace Add Food.
 * Clicking the selected row again clears the selection.
 *
 * <p>Search requests are delegated to SearchFoodController.
 * This view does not directly access the food repository
 * or implement food-search business logic.
 */
public class FoodBankView extends JPanel {

    /** Index of the hidden food ID column. */
    private static final int FOOD_ID_COLUMN = 5;

    /** Controller for retrieving all saved foods. */
    private final ViewFoodBankController viewController;

    /** View model for retrieving all saved foods. */
    private final ViewFoodBankViewModel viewViewModel;

    /** Controller for searching saved foods. */
    private final SearchFoodController searchController;

    /** View model containing search results. */
    private final SearchFoodViewModel searchViewModel;

    /** Table model storing displayed food information. */
    private final DefaultTableModel tableModel;

    /** Table displaying the food entries. */
    private final JTable foodTable;

    /** Search field for filtering foods by name. */
    private final JTextField searchField;

    /** Button for clearing the search query. */
    private final JButton clearButton;

    /** Button for opening Add Food options. */
    private final JButton addButton;

    /** Menu item for navigating to manual food entry. */
    private final JMenuItem manualAddItem;

    /** Button reserved for editing a selected food. */
    private final JButton editButton;

    /** Button reserved for deleting a selected food. */
    private final JButton deleteButton;

    /** Panel containing context-sensitive action buttons. */
    private JPanel buttonPanel;

    /** Label displaying food counts and selection status. */
    private final JLabel informationLabel;

    /** Label displaying retrieval and search messages. */
    private final JLabel messageLabel;

    /** Navigation callback for manual food entry. */
    private Runnable manualAddFoodAction;

    /** Prevents selection listeners from reacting to table rebuilding. */
    private boolean updatingTable;

    /**
     * Constructs the unified Food Bank view.
     *
     * @param viewController controller for View Food Bank
     * @param viewViewModel view model for View Food Bank
     * @param searchController controller for Search Food
     * @param searchViewModel view model for Search Food
     * @throws IllegalArgumentException if a dependency is null
     */
    public FoodBankView(
            ViewFoodBankController viewController,
            ViewFoodBankViewModel viewViewModel,
            SearchFoodController searchController,
            SearchFoodViewModel searchViewModel) {

        if (viewController == null
                || viewViewModel == null
                || searchController == null
                || searchViewModel == null) {

            throw new IllegalArgumentException(
                    "Food Bank view dependencies cannot be null.");
        }

        this.viewController = viewController;
        this.viewViewModel = viewViewModel;
        this.searchController = searchController;
        this.searchViewModel = searchViewModel;

        String[] columns = {
                "Food Name",
                "Calories (kcal/100g)",
                "Protein (g/100g)",
                "Carbs (g/100g)",
                "Fat (g/100g)",
                "Food ID"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        foodTable = createFoodTable();

        searchField = new JTextField(24);
        clearButton = new JButton("Clear");

        manualAddItem = new JMenuItem("Manual Entry");
        addButton = createAddButton();

        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");

        informationLabel = new JLabel(
                "0 foods - Select a row to edit or delete");

        messageLabel = new JLabel(" ");

        initializeUI();
        registerListeners();
    }

    /**
     * Creates a JTable supporting click-to-deselect behavior.
     *
     * <p>Clicking an unselected row uses JTable's normal
     * selection handling. Clicking an already-selected row
     * clears the selection before JTable processes the event.
     *
     * <p>Switching from one row to another therefore requires
     * only one click and does not temporarily clear the
     * selection.
     *
     * @return configured food table
     */
    private JTable createFoodTable() {
        return new JTable(tableModel) {

            /** Whether the current toggle click is being consumed. */
            private boolean consumingToggleClick;

            @Override
            protected void processMouseEvent(MouseEvent event) {
                int eventId = event.getID();

                if (eventId == MouseEvent.MOUSE_PRESSED) {
                    consumingToggleClick = false;

                    int modifierMask =
                            InputEvent.SHIFT_DOWN_MASK
                                    | InputEvent.CTRL_DOWN_MASK
                                    | InputEvent.ALT_DOWN_MASK
                                    | InputEvent.META_DOWN_MASK;

                    boolean plainLeftClick =
                            SwingUtilities.isLeftMouseButton(event)
                                    && (event.getModifiersEx()
                                    & modifierMask) == 0;

                    int clickedRow =
                            rowAtPoint(event.getPoint());

                    boolean clickedSelectedRow =
                            clickedRow >= 0
                                    && getSelectedRowCount() == 1
                                    && isRowSelected(clickedRow);

                    if (plainLeftClick && clickedSelectedRow) {
                        clearSelection();
                        consumingToggleClick = true;
                        event.consume();
                        return;
                    }
                }

                if (consumingToggleClick
                        && (eventId == MouseEvent.MOUSE_RELEASED
                        || eventId == MouseEvent.MOUSE_CLICKED)) {

                    event.consume();

                    if (eventId == MouseEvent.MOUSE_CLICKED) {
                        consumingToggleClick = false;
                    }

                    return;
                }

                super.processMouseEvent(event);
            }
        };
    }

    /**
     * Creates and arranges the Food Bank UI.
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        initializeHeader();
        initializeFoodTable();
        initializeFooter();
    }

    /**
     * Initializes the Food Bank title, description,
     * search field, and Clear button.
     */
    private void initializeHeader() {
        JPanel headerPanel = new JPanel(
                new BorderLayout(0, 10));

        JPanel titlePanel = new JPanel(
                new BorderLayout(0, 5));

        JLabel titleLabel = new JLabel("Food Bank");

        JLabel descriptionLabel = new JLabel(
                "Manage your saved foods. "
                        + "Nutritional values are shown per 100g.");

        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(descriptionLabel, BorderLayout.SOUTH);

        headerPanel.add(titlePanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(
                new BorderLayout(10, 0));

        searchField.setToolTipText(
                "Search saved foods by name");

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(clearButton, BorderLayout.EAST);

        headerPanel.add(searchPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Initializes the food table and its display properties.
     */
    private void initializeFoodTable() {
        foodTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        foodTable.setRowSelectionAllowed(true);
        foodTable.setColumnSelectionAllowed(false);

        foodTable.getTableHeader()
                .setReorderingAllowed(false);

        foodTable.setRowHeight(32);
        foodTable.setFillsViewportHeight(true);

        // Keep UUIDs in the model but hide them from users.
        foodTable.removeColumn(
                foodTable.getColumnModel().getColumn(
                        FOOD_ID_COLUMN));

        JScrollPane scrollPane =
                new JScrollPane(foodTable);

        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Initializes the bottom information panel and
     * context-sensitive Food Bank action buttons.
     */
    private void initializeFooter() {
        JPanel bottomPanel = new JPanel(
                new BorderLayout(10, 0));

        JPanel informationPanel = new JPanel(
                new BorderLayout(0, 5));

        informationPanel.add(
                informationLabel, BorderLayout.NORTH);

        informationPanel.add(
                messageLabel, BorderLayout.SOUTH);

        bottomPanel.add(
                informationPanel, BorderLayout.CENTER);

        buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        addButton.setVisible(true);
        editButton.setVisible(false);
        deleteButton.setVisible(false);

        // Enable these after implementing their use cases.
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);

        editButton.setToolTipText(
                "Edit Food is not implemented yet.");

        deleteButton.setToolTipText(
                "Delete Food is not implemented yet.");

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(addButton);

        bottomPanel.add(
                buttonPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates the Add Food button and popup menu.
     *
     * <p>Manual Entry navigates to the existing Add Food
     * screen through an application-provided callback.
     *
     * <p>External nutrition database lookup remains disabled
     * until its use case is implemented.
     *
     * @return configured Add Food button
     */
    private JButton createAddButton() {
        JButton button = new JButton("+ Add Food");

        JPopupMenu addMenu = new JPopupMenu();

        manualAddItem.setEnabled(false);

        manualAddItem.addActionListener(event -> {
            if (manualAddFoodAction != null) {
                manualAddFoodAction.run();
            }
        });

        JMenuItem externalSearchItem =
                new JMenuItem("Auto-fill from Database");

        externalSearchItem.setEnabled(false);

        externalSearchItem.setToolTipText(
                "External nutrition lookup is not implemented yet.");

        addMenu.add(manualAddItem);
        addMenu.add(externalSearchItem);

        button.addActionListener(event ->
                addMenu.show(
                        button,
                        0,
                        button.getHeight()));

        return button;
    }

    /**
     * Registers listeners for View Food Bank results,
     * Search Food results, text changes, and row selection.
     */
    private void registerListeners() {

        // Handle updates to the complete Food Bank.
        viewViewModel.addPropertyChangeListener(event -> {
            if (ViewFoodBankViewModel.FOOD_BANK_PROPERTY
                    .equals(event.getPropertyName())) {

                runOnEventDispatchThread(
                        this::updateFoodBankView);
            }
        });

        // Handle updates to Search Food results.
        searchViewModel.addPropertyChangeListener(event -> {
            if (SearchFoodViewModel.SEARCH_RESULT_PROPERTY
                    .equals(event.getPropertyName())) {

                runOnEventDispatchThread(
                        this::updateSearchView);
            }
        });

        // Perform a search whenever the query changes.
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent event) {
                        performSearch();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent event) {
                        performSearch();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent event) {
                        performSearch();
                    }
                });

        // Clear the query to display all saved foods.
        clearButton.addActionListener(event -> {
            searchField.setText("");
        });

        foodTable.getSelectionModel()
                .addListSelectionListener(
                        this::handleSelectionChanged);
    }

    /**
     * Runs a UI update on the Swing event dispatch thread.
     *
     * @param action action modifying the Swing interface
     */
    private void runOnEventDispatchThread(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        }
        else {
            SwingUtilities.invokeLater(action);
        }
    }

    /**
     * Requests matching foods using the current search query.
     *
     * <p>The controller delegates filtering and sorting to
     * the Search Food interactor.
     *
     * <p>An empty query retrieves all saved foods.
     */
    private void performSearch() {
        searchController.execute(searchField.getText());
    }

    /**
     * Updates the display after the View Food Bank use case
     * retrieves the latest stored foods.
     *
     * <p>If a search query is active, the query is reapplied
     * to the updated repository contents.
     *
     * <p>When no query is active, the complete Food Bank
     * results are displayed directly.
     */
    private void updateFoodBankView() {
        if (!viewViewModel.isSuccess()) {
            renderFailure(viewViewModel.getMessage());
            return;
        }

        if (!searchField.getText().trim().isEmpty()) {
            performSearch();
            return;
        }

        populateFromFoodBank();
    }

    /**
     * Displays the results provided by View Food Bank.
     */
    private void populateFromFoodBank() {
        String previousId = getSelectedFoodId();

        updatingTable = true;

        try {
            tableModel.setRowCount(0);

            List<FoodItem> foods = viewViewModel.getFoods();

            for (FoodItem food : foods) {
                NutritionTotals nutrition =
                        food.getNutritionPer100g();

                addFoodRow(
                        food.getId(),
                        food.getName(),
                        nutrition.getCalories(),
                        nutrition.getProtein(),
                        nutrition.getCarbs(),
                        nutrition.getFat());
            }

            restoreSelection(previousId);
        }
        finally {
            updatingTable = false;
        }

        messageLabel.setText(viewViewModel.getMessage());

        updateActionButtons();
        updateInformationLabel();
    }

    /**
     * Updates the table using the latest Search Food results.
     *
     * <p>Preserves the selected food if it remains present
     * in the filtered results.
     */
    private void updateSearchView() {
        if (!searchViewModel.isSuccess()) {
            renderFailure(searchViewModel.getMessage());
            return;
        }

        String previousId = getSelectedFoodId();

        updatingTable = true;

        try {
            tableModel.setRowCount(0);

            List<FoodData> foods = searchViewModel.getFoods();

            for (FoodData food : foods) {
                addFoodRow(
                        food.getId(),
                        food.getName(),
                        food.getCalories(),
                        food.getProtein(),
                        food.getCarbs(),
                        food.getFat());
            }

            restoreSelection(previousId);
        }
        finally {
            updatingTable = false;
        }

        messageLabel.setText(searchViewModel.getMessage());

        updateActionButtons();
        updateInformationLabel();
    }

    /**
     * Appends one food entry to the displayed table.
     *
     * <p>The supplied values are presentation data only.
     * No food entities or repository records are modified.
     *
     * @param id unique food identifier
     * @param name food name
     * @param calories calories per 100g
     * @param protein protein per 100g
     * @param carbs carbohydrates per 100g
     * @param fat fat per 100g
     */
    private void addFoodRow(
            String id,
            String name,
            double calories,
            double protein,
            double carbs,
            double fat) {

        Object[] row = {
                name,
                calories,
                protein,
                carbs,
                fat,
                id
        };

        tableModel.addRow(row);
    }

    /**
     * Displays a retrieval or search failure.
     *
     * <p>Clears stale food results and selection before
     * showing the error message.
     *
     * @param errorMessage message describing the failure
     */
    private void renderFailure(String errorMessage) {
        updatingTable = true;

        try {
            tableModel.setRowCount(0);
            foodTable.clearSelection();
        }
        finally {
            updatingTable = false;
        }

        messageLabel.setText(errorMessage);

        updateActionButtons();
        updateInformationLabel();
    }

    /**
     * Handles changes to the selected food.
     *
     * <p>Selection events generated while rebuilding
     * the table are ignored. The action buttons are
     * updated after the table has been repopulated.
     *
     * @param event table selection event
     */
    private void handleSelectionChanged(
            ListSelectionEvent event) {

        if (event.getValueIsAdjusting() || updatingTable) {
            return;
        }

        updateActionButtons();
        updateInformationLabel();
    }

    /**
     * Updates the context-sensitive action buttons.
     *
     * <p>Shows Add Food when nothing is selected and
     * Edit/Delete when a food is selected.
     */
    private void updateActionButtons() {
        boolean hasSelection = getSelectedFoodId() != null;

        addButton.setVisible(!hasSelection);
        editButton.setVisible(hasSelection);
        deleteButton.setVisible(hasSelection);

        // These are enabled when their use cases are connected.
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);

        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    /**
     * Updates the displayed food count and selection status.
     */
    private void updateInformationLabel() {
        int visibleFoods = foodTable.getRowCount();

        boolean hasSelection = getSelectedFoodId() != null;

        String selectionMessage;

        if (hasSelection) {
            selectionMessage = "1 food selected";
        }
        else {
            selectionMessage =
                    "Select a row to edit or delete";
        }

        informationLabel.setText(
                visibleFoods + " foods displayed - "
                        + selectionMessage);
    }

    /**
     * Registers the application's manual food-entry callback.
     *
     * <p>The application's main window supplies the callback
     * that navigates to its existing Add Food tab.
     *
     * @param action callback for displaying manual food entry
     * @throws IllegalArgumentException if the action is null
     */
    public void setManualAddFoodAction(Runnable action) {
        if (action == null) {
            throw new IllegalArgumentException(
                    "Manual Add Food action cannot be null.");
        }

        manualAddFoodAction = action;
        manualAddItem.setEnabled(true);
    }

    /**
     * Returns the identifier of the selected food.
     *
     * @return selected food ID, or null if no food is selected
     */
    public String getSelectedFoodId() {
        return getFoodIdAtViewRow(foodTable.getSelectedRow());
    }

    /**
     * Retrieves the food identifier associated with a view row.
     *
     * <p>The displayed row is converted to a model row so
     * identifiers remain correct if the table is reordered.
     *
     * @param viewRow row index in the displayed table
     * @return food ID, or null if the row is invalid
     */
    private String getFoodIdAtViewRow(int viewRow) {
        if (viewRow < 0 || viewRow >= foodTable.getRowCount()) {
            return null;
        }

        int modelRow =
                foodTable.convertRowIndexToModel(viewRow);

        Object identifier =
                tableModel.getValueAt(modelRow, FOOD_ID_COLUMN);

        return identifier == null
                ? null
                : identifier.toString();
    }

    /**
     * Requests the latest food bank data.
     *
     * <p>Called by the application's tab-change listener.
     * The View Food Bank result listener reapplies any
     * active search query after retrieval.
     */
    public void refreshFoodBank() {
        viewController.execute();
    }

    /**
     * Restores a selected food using its unique identifier.
     *
     * <p>If the food is absent from the current results,
     * the table remains without a selection.
     *
     * @param foodId identifier of the previously selected food
     */
    private void restoreSelection(String foodId) {
        if (foodId == null) {
            return;
        }

        for (int row = 0; row < tableModel.getRowCount(); row++) {
            Object identifier =
                    tableModel.getValueAt(row, FOOD_ID_COLUMN);

            if (foodId.equals(identifier)) {
                int viewRow =
                        foodTable.convertRowIndexToView(row);

                if (viewRow >= 0) {
                    foodTable.setRowSelectionInterval(
                            viewRow, viewRow);
                }

                return;
            }
        }
    }
}