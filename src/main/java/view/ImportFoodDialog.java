package view;

import interface_adapter.add_food.AddFoodController;
import interface_adapter.add_food.AddFoodViewModel;
import interface_adapter.import_food.ImportFoodController;
import interface_adapter.import_food.ImportFoodViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/**
 * Modal Swing dialog for searching and importing foods
 * from an external nutritional database.
 *
 * <p>The dialog owns Swing components, handles user
 * interactions, and schedules UI updates on the Swing
 * Event Dispatch Thread (EDT).</p>
 *
 * <p>External searches are delegated through the
 * Import Food controller and run using a SwingWorker
 * to prevent blocking the UI.</p>
 *
 * <p>Retrieved food information is displayed through
 * the Import Food ViewModel. Users may edit nutritional
 * values before saving the selected food through the
 * existing Add Food controller.</p>
 *
 * <p>The dialog captures immutable result snapshots
 * before dispatching updates to the EDT, preventing
 * queued callbacks from reading subsequently modified
 * ViewModel state.</p>
 *
 * <p>All nutritional values are expressed per 100 grams.</p>
 */
@SuppressWarnings("java:S1948")
public class ImportFoodDialog extends JDialog {

    /** Controller responsible for external food searches. */
    private final ImportFoodController importController;

    /** View model containing external search results. */
    private final ImportFoodViewModel importViewModel;

    /** Existing controller for adding foods locally. */
    private final AddFoodController addController;

    /** View model containing Add Food operation results. */
    private final AddFoodViewModel addViewModel;

    /** Field containing the external food search query. */
    private final JTextField searchField;

    /** Button for executing an external food search. */
    private final JButton searchButton;

    /** Table model for matching external food results. */
    private final DefaultTableModel tableModel;

    /** Table displaying matching foods. */
    private final JTable resultsTable;

    /** Editable name of the selected food. */
    private final JTextField nameField;

    /** Editable calories per 100 grams. */
    private final JTextField caloriesField;

    /** Editable protein per 100 grams. */
    private final JTextField proteinField;

    /** Editable carbohydrates per 100 grams. */
    private final JTextField carbsField;

    /** Editable fat per 100 grams. */
    private final JTextField fatField;

    /** Button for saving a selected food locally. */
    private final JButton importButton;

    /** Label displaying search and validation messages. */
    private final JLabel statusLabel;

    /** Listener observing external food search results. */
    private final PropertyChangeListener importListener;

    /** Listener observing Add Food results. */
    private final PropertyChangeListener addListener;

    /** Foods displayed in the current search results table. */
    private List<ImportFoodViewModel.FoodData> results =
            List.of();

    /** Background worker executing the current search. */
    private SwingWorker<Void, Void> searchWorker;

    /** Whether a search is currently running. */
    private boolean searching;

    /** Whether a food was successfully added to the Food Bank. */
    private boolean added;

    /**
     * Constructs the Import Food dialog.
     *
     * @param owner parent application window
     * @param importController controller for external searching
     * @param importViewModel view model for external results
     * @param addController controller for saving foods locally
     * @param addViewModel view model for local Add Food results
     * @throws IllegalArgumentException if a dependency is null
     */
    public ImportFoodDialog(
            Window owner,
            ImportFoodController importController,
            ImportFoodViewModel importViewModel,
            AddFoodController addController,
            AddFoodViewModel addViewModel) {

        super(owner, "Import Food from Database",
                ModalityType.APPLICATION_MODAL);

        if (importController == null
                || importViewModel == null
                || addController == null
                || addViewModel == null) {

            throw new IllegalArgumentException(
                    "Import Food dialog dependencies cannot be null.");
        }

        this.importController = importController;
        this.importViewModel = importViewModel;
        this.addController = addController;
        this.addViewModel = addViewModel;

        searchField = new JTextField(25);
        searchButton = new JButton("Search");

        String[] columns = {
                "Food Name",
                "Calories (kcal)",
                "Protein (g)",
                "Carbs (g)",
                "Fat (g)"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);

        nameField = new JTextField(25);
        caloriesField = new JTextField(12);
        proteinField = new JTextField(12);
        carbsField = new JTextField(12);
        fatField = new JTextField(12);

        importButton = new JButton("Add to Food Bank");

        statusLabel = new JLabel(
                "Enter a food name to search the external database.");

        searching = false;
        added = false;

        initializeUI();

        importListener = this::handleImportResult;
        addListener = this::handleAddResult;

        importViewModel.addPropertyChangeListener(importListener);
        addViewModel.addPropertyChangeListener(addListener);

        setSize(850, 600);
        setLocationRelativeTo(owner);
    }

    /**
     * Initializes the dialog layout and components.
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel contentPanel = new JPanel(
                new BorderLayout(10, 10));

        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        contentPanel.add(
                createSearchPanel(),
                BorderLayout.NORTH);

        contentPanel.add(
                createResultsPanel(),
                BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
                new BorderLayout(0, 10));

        bottomPanel.add(
                createPreviewPanel(),
                BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(
                new BorderLayout(0, 8));

        footerPanel.add(
                statusLabel,
                BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        JButton cancelButton = new JButton("Cancel");

        cancelButton.addActionListener(
                event -> dispose());

        importButton.addActionListener(
                event -> submitSelectedFood());

        importButton.setEnabled(false);

        buttonPanel.add(cancelButton);
        buttonPanel.add(importButton);

        footerPanel.add(
                buttonPanel,
                BorderLayout.SOUTH);

        bottomPanel.add(
                footerPanel,
                BorderLayout.SOUTH);

        contentPanel.add(
                bottomPanel,
                BorderLayout.SOUTH);

        add(contentPanel, BorderLayout.CENTER);

        getRootPane().setDefaultButton(searchButton);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * Creates the search query field and search button.
     *
     * @return configured search panel
     */
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(
                new BorderLayout(10, 8));

        JLabel description = new JLabel(
                "Search nutritional information "
                        + "from USDA FoodData Central.");

        panel.add(description, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(
                new BorderLayout(10, 0));

        searchField.setToolTipText(
                "Enter a food name, such as banana or chicken breast.");

        searchButton.addActionListener(
                event -> performSearch());

        inputPanel.add(
                searchField,
                BorderLayout.CENTER);

        inputPanel.add(
                searchButton,
                BorderLayout.EAST);

        panel.add(inputPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the table displaying external search results.
     *
     * @return configured results panel
     */
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(
                new BorderLayout(0, 8));

        panel.add(
                new JLabel("Search Results"),
                BorderLayout.NORTH);

        resultsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        resultsTable.setRowHeight(28);
        resultsTable.setFillsViewportHeight(true);

        resultsTable.getTableHeader()
                .setReorderingAllowed(false);

        resultsTable.getSelectionModel()
                .addListSelectionListener(event -> {
                    if (!event.getValueIsAdjusting()) {
                        updateSelectedFood();
                    }
                });

        panel.add(
                new JScrollPane(resultsTable),
                BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates the editable nutritional preview.
     *
     * @return panel containing the selected food fields
     */
    private JPanel createPreviewPanel() {
        JPanel panel = new JPanel(
                new BorderLayout(0, 8));

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Selected Food - Values per 100g"));

        JPanel formPanel = new JPanel(
                new GridBagLayout());

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.insets =
                new Insets(4, 6, 4, 6);

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        addFormRow(
                formPanel, constraints,
                0, "Food Name:", nameField);

        addFormRow(
                formPanel, constraints,
                1, "Calories (kcal):", caloriesField);

        addFormRow(
                formPanel, constraints,
                2, "Protein (g):", proteinField);

        addFormRow(
                formPanel, constraints,
                3, "Carbs (g):", carbsField);

        addFormRow(
                formPanel, constraints,
                4, "Fat (g):", fatField);

        setPreviewEnabled(false);

        panel.add(
                formPanel, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Adds a labeled text field to a form.
     *
     * @param panel destination panel
     * @param constraints layout constraints
     * @param row form row index
     * @param labelText displayed label
     * @param field editable text field
     */
    private void addFormRow(
            JPanel panel,
            GridBagConstraints constraints,
            int row,
            String labelText,
            JTextField field) {

        constraints.gridy = row;

        constraints.gridx = 0;
        constraints.weightx = 0;

        panel.add(new JLabel(labelText), constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;

        panel.add(field, constraints);
    }

    /**
     * Starts a background external food search.
     *
     * <p>Search requests are initiated from the EDT,
     * but the controller executes on a background thread.</p>
     *
     * <p>While a search is running, search controls are
     * disabled to prevent overlapping requests.</p>
     */
    private void performSearch() {
        if (searching) {
            return;
        }

        String query = searchField.getText().trim();

        if (query.isEmpty()) {
            statusLabel.setText(
                    "Please enter a food name to search.");
            return;
        }

        searching = true;

        searchButton.setEnabled(false);
        searchField.setEnabled(false);

        clearResults();

        statusLabel.setText(
                "Searching the nutritional database...");

        searchWorker = new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() {
                importController.execute(query);
                return null;
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }

                try {
                    get();
                }
                catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();

                    showSearchError(
                            "The search was interrupted.");
                }
                catch (ExecutionException exception) {
                    showSearchError(
                            "An unexpected error occurred "
                                    + "while searching.");
                }
                catch (CancellationException exception) {
                    // Canceled searches require no update.
                }
            }
        };

        searchWorker.execute();
    }

    /**
     * Receives a notification that the Import Food
     * ViewModel has changed.
     *
     * <p>Captures the current state immediately on the
     * notifying thread, before scheduling the Swing
     * update. This avoids reading a potentially newer
     * ViewModel state when the EDT processes the callback.</p>
     *
     * <p>The copied food list is immutable, and the
     * individual FoodData objects are immutable.</p>
     *
     * @param event property change notification
     */
    private void handleImportResult(
            PropertyChangeEvent event) {

        if (!ImportFoodViewModel.SEARCH_RESULT_PROPERTY
                .equals(event.getPropertyName())) {
            return;
        }

        // Capture the entire presentation result together
        // on the thread that published the notification.
        final boolean success =
                importViewModel.isSuccess();

        final String message =
                importViewModel.getMessage();

        final List<ImportFoodViewModel.FoodData> foods =
                List.copyOf(importViewModel.getFoods());

        Runnable update = () ->
                displaySearchResult(success, message, foods);

        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        }
        else {
            SwingUtilities.invokeLater(update);
        }
    }

    /**
     * Displays an immutable snapshot of a completed
     * external food search.
     *
     * <p>This method is executed only on Swing's EDT.
     * It updates search controls, the results table,
     * and the nutritional preview.</p>
     *
     * @param success whether the external search succeeded
     * @param message user-facing search result message
     * @param foods immutable matching food results
     */
    private void displaySearchResult(
            boolean success,
            String message,
            List<ImportFoodViewModel.FoodData> foods) {

        // Ignore callbacks scheduled before the dialog closed.
        if (!isDisplayable()) {
            return;
        }

        searching = false;

        searchButton.setEnabled(true);
        searchField.setEnabled(true);

        clearResults();

        statusLabel.setText(message);

        if (!success) {
            return;
        }

        results = foods;

        for (ImportFoodViewModel.FoodData food : results) {
            tableModel.addRow(new Object[]{
                    food.getName(),
                    food.getCalories(),
                    food.getProtein(),
                    food.getCarbs(),
                    food.getFat()
            });
        }

        if (!results.isEmpty()) {
            resultsTable.setRowSelectionInterval(0, 0);
        }
    }

    /**
     * Updates the nutritional preview after a result
     * has been selected.
     */
    private void updateSelectedFood() {
        int viewRow = resultsTable.getSelectedRow();

        if (viewRow < 0 || results.isEmpty()) {
            clearPreview();
            return;
        }

        int modelRow =
                resultsTable.convertRowIndexToModel(viewRow);

        if (modelRow < 0 || modelRow >= results.size()) {
            clearPreview();
            return;
        }

        ImportFoodViewModel.FoodData food =
                results.get(modelRow);

        nameField.setText(food.getName());

        caloriesField.setText(
                Double.toString(food.getCalories()));

        proteinField.setText(
                Double.toString(food.getProtein()));

        carbsField.setText(
                Double.toString(food.getCarbs()));

        fatField.setText(
                Double.toString(food.getFat()));

        setPreviewEnabled(true);
        importButton.setEnabled(true);
    }

    /**
     * Submits the selected food through the existing
     * Add Food use case.
     *
     * <p>The dialog parses numeric text fields.
     * Business validation, duplicate-name checking,
     * and persistence remain in AddFoodInteractor
     * and its data access interface.</p>
     */
    private void submitSelectedFood() {
        if (resultsTable.getSelectedRow() < 0
                || searching) {
            return;
        }

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            statusLabel.setText(
                    "Food name cannot be empty.");
            return;
        }

        try {
            double calories = Double.parseDouble(
                    caloriesField.getText().trim());

            double protein = Double.parseDouble(
                    proteinField.getText().trim());

            double carbs = Double.parseDouble(
                    carbsField.getText().trim());

            double fat = Double.parseDouble(
                    fatField.getText().trim());

            addController.execute(
                    name,
                    calories,
                    protein,
                    carbs,
                    fat);
        }
        catch (NumberFormatException exception) {
            statusLabel.setText(
                    "Please enter valid numbers "
                            + "for all nutritional values.");
        }
    }

    /**
     * Receives the result of the Add Food operation.
     *
     * <p>On success, marks the import as completed
     * and closes the dialog. On failure, displays the
     * error without losing the user's input.</p>
     *
     * @param event Add Food property change event
     */
    private void handleAddResult(
            PropertyChangeEvent event) {

        if (!"addFoodResult".equals(event.getPropertyName())) {
            return;
        }

        if (!SwingUtilities.isEventDispatchThread()) {
            // Add Food currently executes synchronously on the
            // EDT, but keep a defensive dispatch for safety.
            SwingUtilities.invokeLater(
                    () -> handleAddResult(event));
            return;
        }

        if (!isDisplayable()) {
            return;
        }

        if (addViewModel.isSuccess()) {
            added = true;
            dispose();
        }
        else {
            statusLabel.setText(
                    addViewModel.getMessage());
        }
    }

    /**
     * Displays an unexpected search error and restores
     * the search controls.
     *
     * @param message error message
     */
    private void showSearchError(String message) {
        searching = false;

        searchButton.setEnabled(true);
        searchField.setEnabled(true);

        clearResults();

        statusLabel.setText(message);
    }

    /**
     * Clears the external search results and preview.
     */
    private void clearResults() {
        results = List.of();

        tableModel.setRowCount(0);
        resultsTable.clearSelection();

        clearPreview();
    }

    /**
     * Clears and disables the nutritional preview.
     */
    private void clearPreview() {
        nameField.setText("");
        caloriesField.setText("");
        proteinField.setText("");
        carbsField.setText("");
        fatField.setText("");

        setPreviewEnabled(false);
        importButton.setEnabled(false);
    }

    /**
     * Enables or disables the nutritional preview fields.
     *
     * @param enabled whether the fields may be edited
     */
    private void setPreviewEnabled(boolean enabled) {
        nameField.setEnabled(enabled);
        caloriesField.setEnabled(enabled);
        proteinField.setEnabled(enabled);
        carbsField.setEnabled(enabled);
        fatField.setEnabled(enabled);
    }

    /**
     * Returns whether the selected food was saved
     * successfully in the local Food Bank.
     *
     * @return true if the food was added
     */
    public boolean isAdded() {
        return added;
    }

    /**
     * Cancels the running search and unregisters
     * listeners when the dialog is disposed.
     *
     * <p>Any previously queued UI updates check whether
     * the dialog is still displayable before applying
     * results.</p>
     */
    @Override
    public void dispose() {
        if (searchWorker != null
                && !searchWorker.isDone()) {

            searchWorker.cancel(true);
        }

        if (importListener != null) {
            importViewModel.removePropertyChangeListener(
                    importListener);
        }

        if (addListener != null) {
            addViewModel.removePropertyChangeListener(
                    addListener);
        }

        super.dispose();
    }
}