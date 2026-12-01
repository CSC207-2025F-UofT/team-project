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
import java.awt.event.HierarchyEvent;
import java.util.List;

/**
 * Swing view for the Food Bank Management feature.
 *
 * <p>Displays saved food items and their nutritional information
 * per 100 grams. Provides the shared interface for adding,
 * searching, editing, and deleting food entries.
 *
 * <p>Food retrieval is delegated to the View Food Bank controller.
 * Future operations will be connected to their corresponding
 * use-case controllers.
 *
 * <p>This class does not directly access the food repository
 * or perform food-management business logic.
 */
public class FoodBankView extends JPanel {

    /** Index of the hidden food identifier column. */
    private static final int FOOD_ID_COLUMN = 5;

    /** Controller responsible for retrieving stored foods. */
    private final ViewFoodBankController controller;

    /** View model containing food bank results and status. */
    private final ViewFoodBankViewModel viewModel;

    /** Table model containing food information and identifiers. */
    private final DefaultTableModel tableModel;

    /** Table displaying food bank entries. */
    private final JTable foodTable;

    /** Field reserved for the Search Food use case. */
    private final JTextField searchField;

    /** Menu item for navigating to manual food entry. */
    private final JMenuItem manualAddItem;

    /** Button reserved for the Edit Food use case. */
    private final JButton editButton;

    /** Button reserved for the Delete Food use case. */
    private final JButton deleteButton;

    /** Label displaying retrieval status and error messages. */
    private final JLabel messageLabel;

    /** Callback supplied by the application for manual food entry. */
    private Runnable manualAddFoodAction;

    /**
     * Constructs the Food Bank view.
     *
     * @param controller controller for the View Food Bank use case
     * @param viewModel view model providing food bank results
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

        foodTable = new JTable(tableModel);
        searchField = new JTextField(24);
        manualAddItem = new JMenuItem("Manual Entry");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        messageLabel = new JLabel(" ");

        initializeUI();
        registerListeners();
    }

    /**
     * Creates and arranges all Swing components.
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        // Header containing the title and Food Bank controls.
        JPanel headerPanel = new JPanel(new BorderLayout(0, 10));

        JLabel titleLabel = new JLabel("Food Bank");
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));

        // Search will be enabled when Search Food is implemented.
        searchField.setToolTipText(
                "Search foods by name (coming soon)");
        searchField.setEnabled(false);
        toolbar.add(searchField, BorderLayout.CENTER);

        JButton addButton = createAddButton();
        toolbar.add(addButton, BorderLayout.EAST);

        headerPanel.add(toolbar, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Configure the food table.
        foodTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        foodTable.setRowSelectionAllowed(true);
        foodTable.setColumnSelectionAllowed(false);
        foodTable.getTableHeader().setReorderingAllowed(false);

        // Keep identifiers in the model but hide them from users.
        foodTable.removeColumn(
                foodTable.getColumnModel().getColumn(
                        FOOD_ID_COLUMN));

        JScrollPane scrollPane = new JScrollPane(foodTable);
        add(scrollPane, BorderLayout.CENTER);

        // Footer containing status and future editing controls.
        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.add(messageLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        editButton.setEnabled(false);
        deleteButton.setEnabled(false);

        editButton.setToolTipText(
                "Edit Food will be available in a future update.");
        deleteButton.setToolTipText(
                "Delete Food will be available in a future update.");

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates the Add Food button and its popup menu.
     *
     * <p>Manual Entry uses an application-provided navigation
     * callback. External database lookup remains disabled
     * until its use case is implemented.
     *
     * @return configured Add Food button
     */
    private JButton createAddButton() {
        JButton addButton = new JButton("Add Food");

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
                "External food lookup is not implemented yet.");

        addMenu.add(manualAddItem);
        addMenu.add(externalSearchItem);

        addButton.addActionListener(event ->
                addMenu.show(addButton, 0, addButton.getHeight()));

        return addButton;
    }

    /**
     * Registers listeners for view-model updates, table
     * selection, and automatic food bank refresh.
     */
    private void registerListeners() {

        viewModel.addPropertyChangeListener(event -> {
            if (ViewFoodBankViewModel.FOOD_BANK_PROPERTY
                    .equals(event.getPropertyName())) {

                if (SwingUtilities.isEventDispatchThread()) {
                    updateView();
                }
                else {
                    SwingUtilities.invokeLater(this::updateView);
                }
            }
        });

        foodTable.getSelectionModel().addListSelectionListener(
                this::handleSelectionChanged);

        // Refresh when the Food Bank becomes visible.
        addHierarchyListener(event -> {
            if ((event.getChangeFlags()
                    & HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {

                refreshFoodBank();
            }
        });
    }

    /**
     * Handles changes to the selected food entry.
     *
     * <p>Edit and Delete remain disabled until their use
     * cases have been implemented and connected.
     *
     * @param event table selection event
     */
    private void handleSelectionChanged(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting()) {
            // Selection is available through getSelectedFoodId().
            // Buttons will be enabled when their controllers exist.
            editButton.setEnabled(false);
            deleteButton.setEnabled(false);
        }
    }

    /**
     * Registers the navigation action for manual food entry.
     *
     * <p>The application should provide a callback that switches
     * to its existing Add Food screen.
     *
     * @param action callback for displaying the Add Food view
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
     * Returns the identifier of the currently selected food.
     *
     * <p>The identifier is retrieved from the hidden model
     * column rather than the visible row position. This keeps
     * selection independent of the table's display order.
     *
     * @return selected food identifier, or null if no row
     *         is selected
     */
    public String getSelectedFoodId() {
        int selectedRow = foodTable.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int modelRow = foodTable.convertRowIndexToModel(
                selectedRow);

        Object identifier = tableModel.getValueAt(
                modelRow, FOOD_ID_COLUMN);

        return identifier == null
                ? null
                : identifier.toString();
    }

    /**
     * Requests the latest food bank data through the controller.
     *
     * <p>Called automatically when the view becomes visible.
     */
    public void refreshFoodBank() {
        controller.execute();
    }

    /**
     * Updates the food table and status message using the
     * latest information from the view model.
     *
     * <p>Attempts to preserve the selected food by identifier
     * when the table is refreshed.
     */
    private void updateView() {
        String previouslySelectedId = getSelectedFoodId();

        tableModel.setRowCount(0);
        messageLabel.setText(viewModel.getMessage());

        if (!viewModel.isSuccess()) {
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
    }

    /**
     * Restores the table selection using a food identifier.
     *
     * <p>If the food is no longer present, no row is selected.
     *
     * @param foodId identifier of the previously selected food
     */
    private void restoreSelection(String foodId) {
        if (foodId == null) {
            return;
        }

        for (int row = 0; row < tableModel.getRowCount(); row++) {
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
