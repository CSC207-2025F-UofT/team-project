package view;

import entity.FoodItem;
import entity.NutritionTotals;

import interface_adapter.add_food.AddFoodController;
import interface_adapter.add_food.AddFoodViewModel;
import interface_adapter.delete_food.DeleteFoodController;
import interface_adapter.delete_food.DeleteFoodViewModel;
import interface_adapter.edit_food.EditFoodController;
import interface_adapter.edit_food.EditFoodViewModel;
import interface_adapter.import_food.ImportFoodController;
import interface_adapter.import_food.ImportFoodViewModel;
import interface_adapter.search_food.SearchFoodController;
import interface_adapter.search_food.SearchFoodViewModel;
import interface_adapter.view_food_bank.ViewFoodBankController;
import interface_adapter.view_food_bank.ViewFoodBankViewModel;

import interface_adapter.search_food.SearchFoodViewModel.FoodData;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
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
import java.awt.Window;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Swing view for the Food Bank Management feature.
 *
 * <p>Provides a unified interface for viewing, searching,
 * adding, editing, deleting, and importing foods.</p>
 *
 * <p>Integrates the View Food Bank, Search Food, Add Food,
 * Edit Food, Delete Food, and Import Food use cases.</p>
 *
 * <p>The food table displays nutritional information per
 * 100 grams. Each entry retains its unique food identifier
 * in a hidden table-model column.</p>
 *
 * <p>When no food is selected, the Add Food button is shown.
 * When a food is selected, Edit and Delete replace Add Food.</p>
 *
 * <p>Adding and editing foods are performed through modal
 * dialogs. Deleting a food requires confirmation.</p>
 *
 * <p>This view does not directly modify food entities
 * or access the repository.</p>
 */
public class FoodBankView extends JPanel {

    /** Index of the hidden food ID column. */
    private static final int FOOD_ID_COLUMN = 5;

    /** Index of the food name column. */
    private static final int FOOD_NAME_COLUMN = 0;

    /** Index of the calorie column. */
    private static final int CALORIES_COLUMN = 1;

    /** Index of the protein column. */
    private static final int PROTEIN_COLUMN = 2;

    /** Index of the carbohydrate column. */
    private static final int CARBS_COLUMN = 3;

    /** Index of the fat column. */
    private static final int FAT_COLUMN = 4;

    /** Controller for retrieving all saved foods. */
    private final ViewFoodBankController viewController;

    /** View model for retrieving all saved foods. */
    private final ViewFoodBankViewModel viewViewModel;

    /** Controller for searching saved foods. */
    private final SearchFoodController searchController;

    /** View model containing search results. */
    private final SearchFoodViewModel searchViewModel;

    /** Controller for adding a new food. */
    private final AddFoodController addController;

    /** View model containing Add Food results. */
    private final AddFoodViewModel addViewModel;

    /** Controller for editing an existing food. */
    private final EditFoodController editController;

    /** View model containing Edit Food results. */
    private final EditFoodViewModel editViewModel;

    /** Controller for deleting an existing food. */
    private final DeleteFoodController deleteController;

    /** View model containing Delete Food results. */
    private final DeleteFoodViewModel deleteViewModel;

    /** Controller for searching the external nutrition database. */
    private final ImportFoodController importController;

    /** View model containing external food search results. */
    private final ImportFoodViewModel importViewModel;

    /** Whether the external nutrition API is configured. */
    private final boolean importFoodAvailable;

    /** Table model storing displayed food information. */
    private final DefaultTableModel tableModel;

    /** Table displaying the food entries. */
    private final JTable foodTable;

    /** Search field for filtering foods by name. */
    private final JTextField searchField;

    /** Button for clearing the search query. */
    private final JButton clearButton;

    /** Button for displaying Add Food options. */
    private final JButton addButton;

    /** Button for editing a selected food. */
    private final JButton editButton;

    /** Button for deleting a selected food. */
    private final JButton deleteButton;

    /** Panel containing context-sensitive action buttons. */
    private JPanel buttonPanel;

    /** Label displaying food counts and selection status. */
    private final JLabel informationLabel;

    /** Label displaying retrieval and operation messages. */
    private final JLabel messageLabel;

    /** Prevents selection listeners from reacting to table rebuilding. */
    private boolean updatingTable;

    /**
     * Constructs the unified Food Bank view.
     *
     * @param viewController controller for View Food Bank
     * @param viewViewModel view model for View Food Bank
     * @param searchController controller for Search Food
     * @param searchViewModel view model for Search Food
     * @param addController controller for Add Food
     * @param addViewModel view model for Add Food
     * @param editController controller for Edit Food
     * @param editViewModel view model for Edit Food
     * @param deleteController controller for Delete Food
     * @param deleteViewModel view model for Delete Food
     * @param importController controller for Import Food
     * @param importViewModel view model for Import Food
     * @param importFoodAvailable whether the USDA API is configured
     * @throws IllegalArgumentException if a dependency is null
     */
    public FoodBankView(
            ViewFoodBankController viewController,
            ViewFoodBankViewModel viewViewModel,
            SearchFoodController searchController,
            SearchFoodViewModel searchViewModel,
            AddFoodController addController,
            AddFoodViewModel addViewModel,
            EditFoodController editController,
            EditFoodViewModel editViewModel,
            DeleteFoodController deleteController,
            DeleteFoodViewModel deleteViewModel,
            ImportFoodController importController,
            ImportFoodViewModel importViewModel,
            boolean importFoodAvailable) {

        if (viewController == null
                || viewViewModel == null
                || searchController == null
                || searchViewModel == null
                || addController == null
                || addViewModel == null
                || editController == null
                || editViewModel == null
                || deleteController == null
                || deleteViewModel == null
                || importController == null
                || importViewModel == null) {

            throw new IllegalArgumentException(
                    "Food Bank view dependencies cannot be null.");
        }

        this.viewController = viewController;
        this.viewViewModel = viewViewModel;
        this.searchController = searchController;
        this.searchViewModel = searchViewModel;
        this.addController = addController;
        this.addViewModel = addViewModel;
        this.editController = editController;
        this.editViewModel = editViewModel;
        this.deleteController = deleteController;
        this.deleteViewModel = deleteViewModel;
        this.importController = importController;
        this.importViewModel = importViewModel;
        this.importFoodAvailable = importFoodAvailable;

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
     * clears the selection before JTable processes the event.</p>
     *
     * <p>Switching from one row to another requires only
     * one click and does not temporarily clear the selection.</p>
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

        // Keep food IDs in the model but hide them from users.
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

        editButton.setEnabled(false);
        deleteButton.setEnabled(false);

        addButton.setToolTipText(
                "Add a new food to the Food Bank.");

        editButton.setToolTipText(
                "Edit the selected food's information.");

        deleteButton.setToolTipText(
                "Delete the selected food from the Food Bank.");

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(addButton);

        bottomPanel.add(
                buttonPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates the Add Food button and its popup menu.
     *
     * <p>Manual Entry opens the existing Add Food dialog.
     * Auto-fill from Database opens Import Food when a
     * USDA API key is configured.</p>
     *
     * @return configured Add Food button
     */
    private JButton createAddButton() {
        JButton button = new JButton("+ Add Food");
        JPopupMenu addMenu = new JPopupMenu();

        JMenuItem manualAddItem = new JMenuItem("Manual Entry");
        manualAddItem.addActionListener(event -> openAddFoodDialog());

        JMenuItem externalSearchItem =
                new JMenuItem("Auto-fill from Database");
        externalSearchItem.setEnabled(importFoodAvailable);
        externalSearchItem.setToolTipText(importFoodAvailable
                ? "Search USDA FoodData Central for nutritional information."
                : "Configure USDA_API_KEY to enable external food searching.");
        externalSearchItem.addActionListener(event -> openImportFoodDialog());

        addMenu.add(manualAddItem);
        addMenu.add(externalSearchItem);

        button.addActionListener(event ->
                addMenu.show(button, 0, button.getHeight()));

        return button;
    }

    /**
     * Registers listeners for View Food Bank results,
     * Search Food results, text changes, row selection,
     * and Add Food, Edit Food, and Delete Food actions.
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

        // Handle the outcome of deleting a food.
        deleteViewModel.addPropertyChangeListener(event -> {
            if (DeleteFoodViewModel.DELETE_RESULT_PROPERTY
                    .equals(event.getPropertyName())) {

                runOnEventDispatchThread(
                        this::updateDeleteFoodResult);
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
        clearButton.addActionListener(event ->
                searchField.setText(""));

        foodTable.getSelectionModel()
                .addListSelectionListener(
                        this::handleSelectionChanged);

        // Open Edit Food for the selected row.
        editButton.addActionListener(event ->
                openEditFoodDialog());

        // Request confirmation before deleting a selected food.
        deleteButton.addActionListener(event ->
                confirmDeleteFood());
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
     * the Search Food interactor.</p>
     *
     * <p>An empty query retrieves all saved foods.</p>
     */
    private void performSearch() {
        searchController.execute(searchField.getText());
    }

    /**
     * Opens a modal dialog for creating a food item.
     *
     * <p>The dialog delegates the request to the Add Food
     * controller and observes the Add Food view model.</p>
     *
     * <p>After a successful addition, the Food Bank is
     * refreshed without clearing the current search query.
     * Canceling the dialog leaves the Food Bank unchanged.</p>
     */
    private void openAddFoodDialog() {
        Window owner =
                SwingUtilities.getWindowAncestor(this);

        AddFoodDialog dialog = new AddFoodDialog(
                owner,
                addController,
                addViewModel);

        dialog.setVisible(true);

        if (dialog.isAdded()) {
            String successMessage =
                    addViewModel.getMessage();

            refreshFoodBank();

            messageLabel.setText(successMessage);
        }
    }

    /**
     * Opens the Import Food dialog for external nutrition lookup.
     *
     * <p>The selected food is saved through the existing Add Food
     * use case, and the Food Bank is refreshed only after a
     * successful import. The active local search is preserved.</p>
     */
    private void openImportFoodDialog() {
        if (!importFoodAvailable) {
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        ImportFoodDialog dialog = new ImportFoodDialog(
                owner,
                importController,
                importViewModel,
                addController,
                addViewModel);

        dialog.setVisible(true);

        if (dialog.isAdded()) {
            String successMessage = addViewModel.getMessage();
            refreshFoodBank();
            messageLabel.setText(successMessage);
        }
    }

    /**
     * Opens an Edit Food dialog with the selected row's
     * existing nutritional information.
     *
     * <p>Values are read from the displayed table rather
     * than from a DAO or entity. The dialog submits
     * updates through the Edit Food controller.</p>
     *
     * <p>After a successful edit, the Food Bank is refreshed
     * without clearing the current search query.</p>
     */
    private void openEditFoodDialog() {
        int viewRow = foodTable.getSelectedRow();

        if (viewRow < 0) {
            return;
        }

        int modelRow =
                foodTable.convertRowIndexToModel(viewRow);

        String foodId =
                getFoodIdAtViewRow(viewRow);

        if (foodId == null) {
            return;
        }

        String name = tableModel.getValueAt(
                modelRow, FOOD_NAME_COLUMN).toString();

        double calories = getNumericValue(
                modelRow, CALORIES_COLUMN);

        double protein = getNumericValue(
                modelRow, PROTEIN_COLUMN);

        double carbs = getNumericValue(
                modelRow, CARBS_COLUMN);

        double fat = getNumericValue(
                modelRow, FAT_COLUMN);

        Window owner =
                SwingUtilities.getWindowAncestor(this);

        EditFoodDialog dialog = new EditFoodDialog(
                owner,
                editController,
                editViewModel,
                foodId,
                name,
                calories,
                protein,
                carbs,
                fat);

        dialog.setVisible(true);

        if (dialog.isSaved()) {
            refreshFoodBank();
        }
    }

    /**
     * Requests confirmation before deleting the selected food.
     *
     * <p>Reads the food ID and name from the selected table
     * row. The food ID is passed to the controller only
     * if the user confirms deletion.</p>
     *
     * <p>Canceling the confirmation dialog leaves the food
     * repository and displayed table unchanged.</p>
     */
    private void confirmDeleteFood() {
        int viewRow = foodTable.getSelectedRow();

        if (viewRow < 0) {
            return;
        }

        int modelRow =
                foodTable.convertRowIndexToModel(viewRow);

        String foodId = getFoodIdAtViewRow(viewRow);

        if (foodId == null) {
            return;
        }

        String foodName = tableModel.getValueAt(
                modelRow, FOOD_NAME_COLUMN).toString();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \""
                        + foodName + "\" from the Food Bank?\n\n"
                        + "This action cannot be undone.",
                "Confirm Delete Food",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            deleteController.execute(foodId);
        }
    }

    /**
     * Updates the Food Bank after a Delete Food request.
     *
     * <p>On success, retrieves the latest food collection.
     * Existing refresh logic reapplies any active search
     * query and clears the deleted row's selection.</p>
     *
     * <p>On failure, preserves the displayed food entries
     * and shows the error message.</p>
     */
    private void updateDeleteFoodResult() {
        if (deleteViewModel.isSuccess()) {
            String successMessage =
                    deleteViewModel.getMessage();

            refreshFoodBank();

            messageLabel.setText(successMessage);
        }
        else {
            messageLabel.setText(
                    deleteViewModel.getMessage());
        }
    }

    /**
     * Returns a nutritional value from the table model.
     *
     * <p>The table stores nutritional values as numbers.
     * This method converts them to double values for
     * initializing the Edit Food dialog.</p>
     *
     * @param modelRow row index in the table model
     * @param column column containing the nutritional value
     * @return nutritional value as a double
     */
    private double getNumericValue(
            int modelRow,
            int column) {

        Number value = (Number) tableModel.getValueAt(
                modelRow, column);

        return value.doubleValue();
    }

    /**
     * Updates the display after the View Food Bank use case
     * retrieves the latest stored foods.
     *
     * <p>If a search query is active, the query is reapplied
     * to the updated repository contents.</p>
     *
     * <p>When no query is active, the complete Food Bank
     * results are displayed directly.</p>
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
     * in the filtered results.</p>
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
     * No food entities or repository records are modified.</p>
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
     * showing the error message.</p>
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
     * updated after the table has been repopulated.</p>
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
     * Edit/Delete when a food is selected.</p>
     */
    private void updateActionButtons() {
        boolean hasSelection =
                getSelectedFoodId() != null;

        addButton.setVisible(!hasSelection);
        editButton.setVisible(hasSelection);
        deleteButton.setVisible(hasSelection);

        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);

        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    /**
     * Updates the displayed food count and selection status.
     */
    private void updateInformationLabel() {
        int visibleFoods = foodTable.getRowCount();

        boolean hasSelection =
                getSelectedFoodId() != null;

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
     * Returns the identifier of the selected food.
     *
     * @return selected food ID, or null if no food is selected
     */
    public String getSelectedFoodId() {
        return getFoodIdAtViewRow(
                foodTable.getSelectedRow());
    }

    /**
     * Retrieves the food identifier associated with a view row.
     *
     * <p>The displayed row is converted to a model row so
     * identifiers remain correct if the table is reordered.</p>
     *
     * @param viewRow row index in the displayed table
     * @return food ID, or null if the row is invalid
     */
    private String getFoodIdAtViewRow(int viewRow) {
        if (viewRow < 0
                || viewRow >= foodTable.getRowCount()) {
            return null;
        }

        int modelRow =
                foodTable.convertRowIndexToModel(viewRow);

        Object identifier =
                tableModel.getValueAt(
                        modelRow, FOOD_ID_COLUMN);

        return identifier == null
                ? null
                : identifier.toString();
    }

    /**
     * Requests the latest food bank data.
     *
     * <p>Called by the application's tab-change listener
     * and after successfully adding, editing, or
     * deleting a food.</p>
     *
     * <p>The View Food Bank result listener reapplies
     * any active search query after retrieval.</p>
     */
    public void refreshFoodBank() {
        viewController.execute();
    }

    /**
     * Restores a selected food using its unique identifier.
     *
     * <p>If the food is absent from the current results,
     * the table remains without a selection.</p>
     *
     * @param foodId identifier of the previously selected food
     */
    private void restoreSelection(String foodId) {
        if (foodId == null) {
            return;
        }

        for (int row = 0;
             row < tableModel.getRowCount();
             row++) {

            Object identifier =
                    tableModel.getValueAt(
                            row, FOOD_ID_COLUMN);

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