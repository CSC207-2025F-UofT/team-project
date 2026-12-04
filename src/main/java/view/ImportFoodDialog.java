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
 * Modal Swing dialog for importing food information
 * from an external nutritional database.
 *
 * <p>Allows users to search for foods, examine matching
 * results, preview nutritional information, and add
 * a selected food to the local Food Bank.</p>
 *
 * <p>External searches are executed using a SwingWorker
 * to prevent blocking Swing's Event Dispatch Thread.</p>
 *
 * <p>This dialog uses the Import Food use case for
 * retrieving external results and delegates saving
 * to the existing Add Food use case.</p>
 *
 * <p>All nutritional values are expressed per 100 grams.</p>
 *
 * <p>The dialog does not directly access either the
 * external API or the local food repository.</p>
 */
public final class ImportFoodDialog extends JDialog {

    /** Controller for external food searches. */
    private final ImportFoodController importController;

    /** View model containing external search results. */
    private final ImportFoodViewModel importViewModel;

    /** Controller for saving a selected food locally. */
    private final AddFoodController addController;

    /** View model reporting local Add Food results. */
    private final AddFoodViewModel addViewModel;

    /** Field containing the external search query. */
    private final JTextField searchField;

    /** Button for starting an external search. */
    private final JButton searchButton;

    /** Table model containing external food results. */
    private final DefaultTableModel tableModel;

    /** Table displaying external food results. */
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

    /** Button for saving the selected food. */
    private final JButton importButton;

    /** Displays search and validation messages. */
    private final JLabel statusLabel;

    /** Listens for Import Food results. */
    private final PropertyChangeListener importListener;

    /** Listens for Add Food results. */
    private final PropertyChangeListener addListener;

    /** Most recent externally retrieved foods. */
    private List<ImportFoodViewModel.FoodData> results =
            List.of();

    /** Background worker responsible for searching. */
    private SwingWorker<Void, Void> searchWorker;

    /** Indicates whether an external search is running. */
    private boolean searching;

    /** Indicates whether a food was successfully saved. */
    private boolean added;

    /**
     * Constructs the Import Food dialog.
     *
     * @param owner parent application window
     * @param importController external search controller
     * @param importViewModel external search view model
     * @param addController existing Add Food controller
     * @param addViewModel existing Add Food view model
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
     * Creates and arranges the dialog components.
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel contentPanel = new JPanel(
                new BorderLayout(10, 10));

        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        JPanel searchPanel = createSearchPanel();
        JPanel resultsPanel = createResultsPanel();
        JPanel previewPanel = createPreviewPanel();

        contentPanel.add(
                searchPanel, BorderLayout.NORTH);

        contentPanel.add(
                resultsPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
                new BorderLayout(0, 10));

        bottomPanel.add(
                previewPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(
                new BorderLayout(0, 8));

        footerPanel.add(
                statusLabel, BorderLayout.NORTH);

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
                buttonPanel, BorderLayout.SOUTH);

        bottomPanel.add(
                footerPanel, BorderLayout.SOUTH);

        contentPanel.add(
                bottomPanel, BorderLayout.SOUTH);

        add(contentPanel, BorderLayout.CENTER);

        getRootPane().setDefaultButton(searchButton);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * Creates the external search controls.
     *
     * @return search panel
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
                searchField, BorderLayout.CENTER);

        inputPanel.add(
                searchButton, BorderLayout.EAST);

        panel.add(inputPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the table of external food search results.
     *
     * @return panel containing the results table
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
     * <p>The values initially come from the external
     * database but may be edited before saving.</p>
     *
     * @return nutritional preview panel
     */
    private JPanel createPreviewPanel() {
        JPanel panel = new JPanel(
                new BorderLayout(0, 8));

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Selected Food — Values per 100g"));

        JPanel formPanel = new JPanel(
                new GridBagLayout());

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.insets = new Insets(4, 6, 4, 6);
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
     * Adds a labeled text field to a GridBagLayout panel.
     *
     * @param panel destination panel
     * @param constraints layout constraints
     * @param row row index
     * @param labelText field label
     * @param field input field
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

        panel.add(
                new JLabel(labelText),
                constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;

        panel.add(field, constraints);
    }

    /**
     * Starts an external food search.
     *
     * <p>The controller is invoked from a SwingWorker
     * so that slow HTTP requests do not freeze the UI.</p>
     *
     * <p>Only one search may run at a time.</p>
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
                    // Canceled searches require no UI update.
                }
            }
        };

        searchWorker.execute();
    }

    /**
     * Receives a completed Import Food search result.
     *
     * <p>The presenter publishes ViewModel changes on
     * Swing's Event Dispatch Thread, so it is safe to
     * update Swing components here.</p>
     *
     * @param event property change event
     */
    private void handleImportResult(
            PropertyChangeEvent event) {

        if (!ImportFoodViewModel.SEARCH_RESULT_PROPERTY
                .equals(event.getPropertyName())) {
            return;
        }

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(
                    () -> handleImportResult(event));
            return;
        }

        if (!isDisplayable()) {
            return;
        }

        searching = false;

        searchButton.setEnabled(true);
        searchField.setEnabled(true);

        clearResults();

        statusLabel.setText(
                importViewModel.getMessage());

        if (!importViewModel.isSuccess()) {
            return;
        }

        results = importViewModel.getFoods();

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
     * Updates the nutritional preview when the user
     * selects a different search result.
     *
     * <p>Uses the table's model row index to identify
     * the matching food in the results list.</p>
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
     * Submits the selected food to the existing
     * Add Food use case.
     *
     * <p>The dialog parses numeric text fields, while
     * business validation and duplicate-name checking
     * remain the responsibility of AddFoodInteractor.</p>
     *
     * <p>No food is saved merely by selecting a search
     * result. Saving occurs only after this action.</p>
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

            // Delegate storage and business validation
            // to the existing Add Food use case.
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
     * Receives the result of saving the selected food.
     *
     * <p>On success, closes the dialog and marks the
     * import as completed.</p>
     *
     * <p>On failure, keeps the dialog open so the user
     * can correct the information or choose another food.</p>
     *
     * @param event Add Food property change event
     */
    private void handleAddResult(
            PropertyChangeEvent event) {

        if (!"addFoodResult".equals(event.getPropertyName())) {
            return;
        }

        if (!SwingUtilities.isEventDispatchThread()) {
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
     * Displays an unexpected search failure and
     * re-enables the search controls.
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
     * Clears the search results and nutritional preview.
     */
    private void clearResults() {
        results = List.of();

        tableModel.setRowCount(0);

        resultsTable.clearSelection();

        clearPreview();
    }

    /**
     * Clears the nutritional preview fields.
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
     * Enables or disables the editable preview fields.
     *
     * @param enabled whether the fields should be editable
     */
    private void setPreviewEnabled(boolean enabled) {
        nameField.setEnabled(enabled);
        caloriesField.setEnabled(enabled);
        proteinField.setEnabled(enabled);
        carbsField.setEnabled(enabled);
        fatField.setEnabled(enabled);
    }

    /**
     * Returns whether a food was successfully imported
     * into the local Food Bank.
     *
     * <p>The parent FoodBankView can use this flag
     * to determine whether it should refresh the table.</p>
     *
     * @return true if the selected food was saved
     */
    public boolean isAdded() {
        return added;
    }

    /**
     * Releases listeners and cancels any running search
     * when the dialog is closed.
     *
     * <p>Prevents disposed dialogs from retaining
     * listeners or updating their UI after closure.</p>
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