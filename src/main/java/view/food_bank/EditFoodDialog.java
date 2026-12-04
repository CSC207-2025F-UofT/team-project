package view.food_bank;

import interface_adapter.food_bank.edit_food.EditFoodController;
import interface_adapter.food_bank.edit_food.EditFoodViewModel;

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
 * Modal dialog for editing an existing food item.
 *
 * <p>Displays the selected food's name and nutritional
 * information in editable fields.</p>
 *
 * <p>When the user saves their changes, the dialog
 * delegates the request to EditFoodController rather
 * than modifying a FoodItem or repository directly.</p>
 *
 * <p>The dialog observes EditFoodViewModel to determine
 * whether the edit succeeded or failed. On success,
 * it closes and allows the Food Bank to refresh.
 * On failure, it remains open and displays the error.</p>
 *
 * <p>All nutritional values are expressed per 100 grams.</p>
 */
public class EditFoodDialog extends JDialog {

    /** Controller responsible for submitting Edit Food requests. */
    private final EditFoodController controller;

    /** View model containing Edit Food results. */
    private final EditFoodViewModel viewModel;

    /** Identifier of the food being edited. */
    private final String foodId;

    /** Editable food name. */
    private final JTextField nameField;

    /** Editable calorie value. */
    private final JTextField caloriesField;

    /** Editable protein value. */
    private final JTextField proteinField;

    /** Editable carbohydrate value. */
    private final JTextField carbsField;

    /** Editable fat value. */
    private final JTextField fatField;

    /** Label displaying validation and persistence errors. */
    private final JLabel errorLabel;

    /** Button used to submit the updated food information. */
    private final JButton saveButton;

    /** Listener observing the outcome of the edit operation. */
    private final PropertyChangeListener resultListener;

    /** Whether the food was successfully updated. */
    private boolean saved;

    /** Identifier of the successfully updated food. */
    private String updatedFoodId;

    /**
     * Constructs an Edit Food dialog with prefilled values.
     *
     * <p>The parent window owns the dialog, ensuring that
     * the popup appears in front of the Food Bank.</p>
     *
     * @param owner parent application window
     * @param controller controller for Edit Food
     * @param viewModel view model for Edit Food results
     * @param foodId unique identifier of the selected food
     * @param name existing food name
     * @param calories existing calories per 100 grams
     * @param protein existing protein per 100 grams
     * @param carbs existing carbohydrates per 100 grams
     * @param fat existing fat per 100 grams
     * @throws IllegalArgumentException if a required
     *         dependency or food identifier is invalid
     */
    public EditFoodDialog(
            Window owner,
            EditFoodController controller,
            EditFoodViewModel viewModel,
            String foodId,
            String name,
            double calories,
            double protein,
            double carbs,
            double fat) {

        super(owner, "Edit Food",
                ModalityType.APPLICATION_MODAL);

        if (controller == null
                || viewModel == null
                || foodId == null
                || foodId.isBlank()
                || name == null) {
            throw new IllegalArgumentException(
                    "Edit Food dialog arguments cannot be invalid.");
        }

        this.controller = controller;
        this.viewModel = viewModel;
        this.foodId = foodId;

        nameField = new JTextField(name, 20);
        caloriesField = new JTextField(
                Double.toString(calories), 12);
        proteinField = new JTextField(
                Double.toString(protein), 12);
        carbsField = new JTextField(
                Double.toString(carbs), 12);
        fatField = new JTextField(
                Double.toString(fat), 12);

        errorLabel = new JLabel(" ");
        saveButton = new JButton("Save Changes");

        saved = false;
        updatedFoodId = null;

        initializeUI();

        resultListener = this::handleEditResult;

        viewModel.addPropertyChangeListener(resultListener);

        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Creates and arranges the dialog's user interface.
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel contentPanel = new JPanel(
                new BorderLayout(10, 10));

        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        JLabel descriptionLabel = new JLabel(
                "Update nutritional information per 100g.");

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

        saveButton.addActionListener(
                event -> submitChanges());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        bottomPanel.add(
                buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(
                bottomPanel, BorderLayout.SOUTH);

        add(contentPanel, BorderLayout.CENTER);

        getRootPane().setDefaultButton(saveButton);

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
     * @param textField editable field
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
     * Validates the form and submits the Edit Food request.
     *
     * <p>Basic text parsing occurs in the view. Business
     * validation, including duplicate-name checks and
     * nutritional constraints, is handled by the interactor.</p>
     */
    private void submitChanges() {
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
                    foodId,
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
     * Responds to a result published by EditFoodViewModel.
     *
     * <p>On success, records the updated food identifier
     * and closes the dialog. On failure, displays the
     * reported error without closing the dialog.</p>
     *
     * @param event property change event
     */
    private void handleEditResult(PropertyChangeEvent event) {
        if (!EditFoodViewModel.EDIT_RESULT_PROPERTY
                .equals(event.getPropertyName())) {
            return;
        }

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(
                    () -> handleEditResult(event));
            return;
        }

        if (viewModel.isSuccess()) {
            saved = true;
            updatedFoodId =
                    viewModel.getUpdatedFoodId();

            dispose();
        }
        else {
            showError(viewModel.getMessage());
        }
    }

    /**
     * Displays an error message below the input fields.
     *
     * @param message user-facing error message
     */
    private void showError(String message) {
        errorLabel.setText(message);
    }

    /**
     * Reports whether the user successfully saved changes.
     *
     * @return true if an edit was completed successfully
     */
    public boolean isSaved() {
        return saved;
    }

    /**
     * Returns the identifier of the updated food.
     *
     * @return updated food ID, or null if no edit was saved
     */
    public String getUpdatedFoodId() {
        return updatedFoodId;
    }

    /**
     * Releases the view model listener when the dialog closes.
     *
     * <p>This prevents closed dialogs from continuing to
     * receive Edit Food result notifications.</p>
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
