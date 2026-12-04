package view.food_bank;

import interface_adapter.food_bank.add_food.AddFoodController;
import interface_adapter.food_bank.add_food.AddFoodViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Modal dialog for adding a new food item.
 *
 * <p>Collects the food name and nutritional information
 * per 100 grams from the user.</p>
 *
 * <p>The dialog delegates Add Food requests to
 * AddFoodController rather than directly modifying
 * food entities or the repository.</p>
 *
 * <p>Observes AddFoodViewModel to determine whether
 * the operation succeeded or failed. On success,
 * the dialog closes so the Food Bank can refresh.
 * On failure, it remains open and displays the error.</p>
 */
public class AddFoodDialog extends JDialog {

    /** Controller responsible for Add Food requests. */
    private final AddFoodController controller;

    /** View model containing Add Food results. */
    private final AddFoodViewModel viewModel;

    /** Input field for the food name. */
    private final JTextField nameField;

    /** Input field for calories per 100 grams. */
    private final JTextField caloriesField;

    /** Input field for protein per 100 grams. */
    private final JTextField proteinField;

    /** Input field for carbohydrates per 100 grams. */
    private final JTextField carbsField;

    /** Input field for fat per 100 grams. */
    private final JTextField fatField;

    /** Label displaying input and business validation errors. */
    private final JLabel errorLabel;

    /** Button submitting the new food information. */
    private final JButton addButton;

    /** Listener observing Add Food results. */
    private final PropertyChangeListener resultListener;

    /** Whether a food was successfully added. */
    private boolean added;

    /**
     * Constructs an Add Food dialog.
     *
     * <p>The dialog is modal and appears relative to
     * the parent application window.</p>
     *
     * @param owner parent application window
     * @param controller controller for Add Food
     * @param viewModel view model for Add Food results
     * @throws IllegalArgumentException if a dependency is null
     */
    public AddFoodDialog(
            Window owner,
            AddFoodController controller,
            AddFoodViewModel viewModel) {

        super(owner, "Add Food",
                ModalityType.APPLICATION_MODAL);

        if (controller == null || viewModel == null) {
            throw new IllegalArgumentException(
                    "Add Food dialog dependencies cannot be null.");
        }

        this.controller = controller;
        this.viewModel = viewModel;

        nameField = new JTextField(20);
        caloriesField = new JTextField(12);
        proteinField = new JTextField(12);
        carbsField = new JTextField(12);
        fatField = new JTextField(12);

        errorLabel = new JLabel(" ");
        addButton = new JButton("Add Food");

        added = false;

        initializeUI();

        resultListener = this::handleAddResult;
        viewModel.addPropertyChangeListener(resultListener);

        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Creates and arranges the Add Food dialog.
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel contentPanel = new JPanel(
                new BorderLayout(10, 10));

        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        JLabel descriptionLabel = new JLabel(
                "Enter nutritional information per 100g.");

        contentPanel.add(
                descriptionLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(
                new GridBagLayout());

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.insets =
                new Insets(5, 5, 5, 5);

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

        contentPanel.add(
                formPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
                new BorderLayout(0, 10));

        bottomPanel.add(
                errorLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        JButton cancelButton =
                new JButton("Cancel");

        cancelButton.addActionListener(
                event -> dispose());

        addButton.addActionListener(
                event -> submitFood());

        buttonPanel.add(cancelButton);
        buttonPanel.add(addButton);

        bottomPanel.add(
                buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(
                bottomPanel, BorderLayout.SOUTH);

        add(contentPanel, BorderLayout.CENTER);

        getRootPane().setDefaultButton(addButton);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
    }

    /**
     * Adds a labeled text field to the form.
     *
     * @param panel form panel
     * @param constraints layout constraints
     * @param row row index
     * @param labelText field label
     * @param textField editable input field
     */
    private void addFormRow(
            JPanel panel,
            GridBagConstraints constraints,
            int row,
            String labelText,
            JTextField textField) {

        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;

        panel.add(
                new JLabel(labelText),
                constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;

        panel.add(textField, constraints);
    }

    /**
     * Validates numeric input and submits an Add Food request.
     *
     * <p>Text parsing occurs in the presentation layer.
     * Business validation, including duplicate-name checks
     * and nutritional constraints, remains the
     * responsibility of the Add Food interactor.</p>
     */
    private void submitFood() {
        errorLabel.setText(" ");

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showError("Food name cannot be empty.");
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

            controller.execute(
                    name,
                    calories,
                    protein,
                    carbs,
                    fat);

        }
        catch (NumberFormatException exception) {
            showError(
                    "Please enter valid numbers for all nutritional values.");
        }
    }

    /**
     * Handles results published by AddFoodViewModel.
     *
     * <p>On success, records the completed operation
     * and closes the dialog. On failure, displays the
     * error message without clearing the user's input.</p>
     *
     * @param event property change notification
     */
    private void handleAddResult(PropertyChangeEvent event) {
        if (!"addFoodResult".equals(event.getPropertyName())) {
            return;
        }

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(
                    () -> handleAddResult(event));
            return;
        }

        if (viewModel.isSuccess()) {
            added = true;
            dispose();
        }
        else {
            showError(viewModel.getMessage());
        }
    }

    /**
     * Displays a validation or persistence error.
     *
     * @param message user-facing error message
     */
    private void showError(String message) {
        errorLabel.setText(message);
    }

    /**
     * Reports whether the user successfully added a food.
     *
     * @return true if a food was added, false otherwise
     */
    public boolean isAdded() {
        return added;
    }

    /**
     * Removes the result listener when the dialog closes.
     *
     * <p>Prevents disposed dialogs from continuing to
     * receive Add Food result notifications.</p>
     */
    @Override
    public void dispose() {
        if (resultListener != null) {
            viewModel.removePropertyChangeListener(
                    resultListener);
        }

        super.dispose();
    }
}