package view;

import entity.FoodItem;
import entity.NutritionTotals;
import interface_adapter.view_food_bank.ViewFoodBankController;
import interface_adapter.view_food_bank.ViewFoodBankViewModel;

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
 * <p>Displays saved foods and their nutritional information
 * per 100 grams in a table.
 *
 * <p>Provides a unified interface for the Add Food, View Food
 * Bank, Search Food, Edit Food, and Delete Food use cases.
 *
 * <p>When no food is selected, the Add Food button is shown.
 * When a food is selected, Edit and Delete replace Add Food.
 *
 * <p>Clicking an already-selected row again clears the
 * selection. Clicking another row selects it immediately.
 *
 * <p>Food retrieval is delegated to the View Food Bank
 * controller. Other operations will be connected to their
 * respective controllers when implemented.
 *
 * <p>This class does not access the food repository directly
 * or perform food-management business logic.
 */
public class FoodBankView extends JPanel {

    /** Model column containing each food's unique identifier. */
    private static final int FOOD_ID_COLUMN = 5;

    /** Controller responsible for retrieving stored foods. */
    private final ViewFoodBankController controller;

    /** View model containing food bank results and status. */
    private final ViewFoodBankViewModel viewModel;

    /** Table model containing food information and identifiers. */
    private final DefaultTableModel tableModel;

    /** Table displaying saved food entries. */
    private final JTable foodTable;

    /** Search field reserved for the Search Food use case. */
    private final JTextField searchField;

    /** Button for clearing the search field. */
    private final JButton clearButton;

    /** Button displaying the Add Food menu. */
    private final JButton addButton;

    /** Menu item for navigating to manual food entry. */
    private final JMenuItem manualAddItem;

    /** Button reserved for the Edit Food use case. */
    private final JButton editButton;

    /** Button reserved for the Delete Food use case. */
    private final JButton deleteButton;

    /** Panel containing context-sensitive action buttons. */
    private JPanel buttonPanel;

    /** Label displaying food counts and selection information. */
    private final JLabel informationLabel;

    /** Label displaying retrieval status and errors. */
    private final JLabel messageLabel;

    /** Application-provided callback for manual food entry. */
    private Runnable manualAddFoodAction;

    /**
     * Constructs the Food Bank view.
     *
     * @param controller controller for the View Food Bank use case
     * @param viewModel view model containing food bank results
     * @throws IllegalArgumentException if a dependency is null
     */
    public FoodBankView(
            ViewFoodBankController controller,
            ViewFoodBankViewModel viewModel) {

        if (controller == null || viewModel == null) {
            throw new IllegalArgumentException(
                    "Food Bank view dependencies cannot be null.");
        }

        this.controller = controller;
        this.viewModel = viewModel;

        String[] columns = {
                "Food Name",
                "Calories (kcal)",
                "Protein (g)",
                "Carbs (g)",
                "Fat (g)",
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
     * Creates a food table with toggleable single-row selection.
     *
     * <p>A normal left-click on an unselected row is handled
     * by JTable, selecting the clicked row immediately.
     *
     * <p>If the user clicks the currently selected row again,
     * the mouse press is intercepted before JTable's default
     * mouse handling. The selection is cleared instead.
     *
     * <p>The remaining events belonging to that click are
     * consumed so they cannot reselect the same row.
     *
     * <p>Modifier-assisted clicks and other mouse interactions
     * retain JTable's default behavior.
     *
     * @return configured food table
     */
    private JTable createFoodTable() {
        return new JTable(tableModel) {

            /** Whether the current click is being consumed. */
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
                                    && event.getClickCount() == 1
                                    && (event.getModifiersEx()
                                    & modifierMask) == 0;

                    int clickedRow = rowAtPoint(event.getPoint());

                    boolean clickedSelectedRow =
                            clickedRow >= 0
                                    && getSelectedRowCount() == 1
                                    && isRowSelected(clickedRow);

                    if (plainLeftClick && clickedSelectedRow) {
                        // Clear before JTable processes the press.
                        clearSelection();

                        // Ignore release/click events from this gesture.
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

                // Normal selection of new or different rows.
                super.processMouseEvent(event);
            }
        };
    }

    /**
     * Creates and arranges the Swing components.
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
     * Initializes the title, description, and search controls.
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

        // Search will be enabled when its use case is connected.
        searchField.setToolTipText(
                "Search foods by name (coming soon)");
        searchField.setEnabled(false);

        clearButton.setEnabled(false);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(clearButton, BorderLayout.EAST);

        headerPanel.add(searchPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Initializes the food table and selection settings.
     */
    private void initializeFoodTable() {
        foodTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        foodTable.setRowSelectionAllowed(true);
        foodTable.setColumnSelectionAllowed(false);

        foodTable.getTableHeader().setReorderingAllowed(false);

        foodTable.setRowHeight(32);
        foodTable.setFillsViewportHeight(true);

        // Keep food IDs in the model but hide them in the UI.
        foodTable.removeColumn(
                foodTable.getColumnModel().getColumn(
                        FOOD_ID_COLUMN));

        JScrollPane scrollPane = new JScrollPane(foodTable);

        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Initializes the footer containing food information,
     * retrieval status, and context-sensitive action buttons.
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

        // Default state: no selection.
        addButton.setVisible(true);

        // Selection state: show Edit and Delete instead.
        editButton.setVisible(false);
        deleteButton.setVisible(false);

        // Enable when their corresponding use cases are ready.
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
     * <p>Manual Entry navigates to the existing Add Food screen
     * through an application-provided callback.
     *
     * <p>External database lookup remains disabled until its
     * corresponding use case is implemented.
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
     * Registers listeners for view-model updates and
     * changes to the selected food.
     */
    private void registerListeners() {
        viewModel.addPropertyChangeListener(event -> {
            if (ViewFoodBankViewModel.FOOD_BANK_PROPERTY
                    .equals(event.getPropertyName())) {

                if (SwingUtilities.isEventDispatchThread()) {
                    updateView();
                }
                else {
                    SwingUtilities.invokeLater(
                            this::updateView);
                }
            }
        });

        foodTable.getSelectionModel()
                .addListSelectionListener(
                        this::handleSelectionChanged);
    }

    /**
     * Handles changes to the selected food in the table.
     *
     * <p>Updates the available actions and food information
     * after the selection has settled.
     *
     * @param event table selection event
     */
    private void handleSelectionChanged(
            ListSelectionEvent event) {

        if (event.getValueIsAdjusting()) {
            return;
        }

        updateActionButtons();
        updateInformationLabel();
    }

    /**
     * Updates the available Food Bank action buttons.
     *
     * <p>Displays Add Food when nothing is selected.
     * Displays Edit and Delete when a food is selected.
     */
    private void updateActionButtons() {
        boolean hasSelection = getSelectedFoodId() != null;

        addButton.setVisible(!hasSelection);
        editButton.setVisible(hasSelection);
        deleteButton.setVisible(hasSelection);

        // Enable these when the use cases are implemented.
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);

        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    /**
     * Updates the displayed food count and selection status.
     */
    private void updateInformationLabel() {
        int totalFoods = tableModel.getRowCount();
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
                visibleFoods
                        + " of "
                        + totalFoods
                        + " foods - "
                        + selectionMessage);
    }

    /**
     * Registers the navigation callback for manual food entry.
     *
     * <p>The application's main window provides an action
     * that switches to the existing Add Food tab.
     *
     * @param action callback for displaying manual entry
     * @throws IllegalArgumentException if action is null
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
     * Returns the unique identifier of the selected food.
     *
     * <p>The identifier is obtained from the hidden table-model
     * column rather than from the displayed row position.
     *
     * @return selected food ID, or null when nothing is selected
     */
    public String getSelectedFoodId() {
        return getFoodIdAtViewRow(
                foodTable.getSelectedRow());
    }

    /**
     * Returns the identifier associated with a displayed row.
     *
     * <p>Converts the view row to its corresponding model row
     * so food IDs remain accurate if table ordering changes.
     *
     * @param viewRow row index in the displayed table
     * @return food identifier, or null for an invalid row
     */
    private String getFoodIdAtViewRow(int viewRow) {
        if (viewRow < 0 || viewRow >= foodTable.getRowCount()) {
            return null;
        }

        int modelRow = foodTable.convertRowIndexToModel(
                viewRow);

        Object identifier = tableModel.getValueAt(
                modelRow, FOOD_ID_COLUMN);

        return identifier == null
                ? null
                : identifier.toString();
    }

    /**
     * Requests the latest food bank data through the controller.
     *
     * <p>Called when the application activates the Food Bank tab.
     */
    public void refreshFoodBank() {
        controller.execute();
    }

    /**
     * Updates the food table and status information using
     * the latest results from the View Food Bank view model.
     *
     * <p>Preserves the selected food by its UUID where possible.
     */
    private void updateView() {
        String previouslySelectedId = getSelectedFoodId();

        tableModel.setRowCount(0);

        messageLabel.setText(viewModel.getMessage());

        if (!viewModel.isSuccess()) {
            updateActionButtons();
            updateInformationLabel();
            return;
        }

        List<FoodItem> foods = viewModel.getFoods();

        for (FoodItem food : foods) {
            NutritionTotals nutrition =
                    food.getNutritionPer100g();

            Object[] row = {
                    food.getName(),
                    nutrition.getCalories(),
                    nutrition.getProtein(),
                    nutrition.getCarbs(),
                    nutrition.getFat(),
                    food.getId().toString()
            };

            tableModel.addRow(row);
        }

        restoreSelection(previouslySelectedId);

        updateActionButtons();
        updateInformationLabel();
    }

    /**
     * Restores the previous selection using its food UUID.
     *
     * <p>If the food is no longer present, no row is selected.
     *
     * @param foodId previously selected food identifier
     */
    private void restoreSelection(String foodId) {
        if (foodId == null) {
            return;
        }

        for (int row = 0;
             row < tableModel.getRowCount();
             row++) {

            Object identifier = tableModel.getValueAt(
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