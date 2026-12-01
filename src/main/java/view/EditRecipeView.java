package view;

import interface_adapter.edit_saved_recipe.EditSavedRecipeController;
import interface_adapter.edit_saved_recipe.EditSavedRecipeState;
import interface_adapter.edit_saved_recipe.EditSavedRecipeViewModel;
import interface_adapter.edit_saved_recipe.EditSavedRecipeViewModelListener;
import interface_adapter.undo_edit.UndoEditController;
import interface_adapter.undo_edit.UndoEditState;
import interface_adapter.undo_edit.UndoEditViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * The edit form for one saved recipe: notes, servings and the ingredient rows.
 * Save sends the form to the Edit Saved Recipe use case and stays on screen to
 * show the result. Undo puts back the recipe as it was before the last save.
 * The recipe name is shown but cannot be edited.
 */
public class EditRecipeView extends JPanel implements EditSavedRecipeViewModelListener {

  private static final String VIEW_NAME = "edit recipe";
  private static final String NO_MESSAGE = " ";
  private static final int NAME_COLUMN = 0;
  private static final int MEASURE_COLUMN = 1;
  private static final Color ERROR_COLOR = new Color(180, 0, 0);
  private static final Color SUCCESS_COLOR = new Color(0, 120, 0);

  private final EditSavedRecipeViewModel editSavedRecipeViewModel;
  private final EditSavedRecipeController editSavedRecipeController;

  private final JLabel recipeNameLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JTextArea notesArea = new JTextArea(4, 30);
  private final JSpinner servingsSpinner =
      new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
  private final DefaultTableModel ingredientTableModel =
      new DefaultTableModel(new Object[] {"Ingredient", "Measure"}, 0);
  private final JTable ingredientTable = new JTable(ingredientTableModel);
  private final JLabel messageLabel = new JLabel(NO_MESSAGE, SwingConstants.CENTER);
  private final JButton undoButton = new JButton("Undo");

  private Runnable onBack = () -> { };
  private UndoEditViewModel undoEditViewModel;
  private UndoEditController undoEditController;

  /**
   * Creates the view. It shows a recipe once the view model is filled.
   *
   * @param editSavedRecipeViewModel the view model behind the form
   * @param editSavedRecipeController the controller called on Save
   */
  public EditRecipeView(EditSavedRecipeViewModel editSavedRecipeViewModel,
                        EditSavedRecipeController editSavedRecipeController) {
    this.editSavedRecipeViewModel = editSavedRecipeViewModel;
    this.editSavedRecipeController = editSavedRecipeController;

    layOutComponents();
    editSavedRecipeViewModel.addListener(this);
  }

  /**
   * Shows the values and the message from the view model.
   */
  @Override
  public void stateChanged() {
    final EditSavedRecipeState state = editSavedRecipeViewModel.getState();
    recipeNameLabel.setText(state.getRecipeName());
    notesArea.setText(state.getNotes());
    servingsSpinner.setValue(state.getServings());
    showIngredients(state.getIngredientNames(), state.getIngredientMeasures());
    showMessage(state.getSuccessMessage(), state.getErrorMessage());
  }

  /**
   * Connects the Undo button to the Undo Edit use case. Until this is called,
   * Undo stays disabled.
   *
   * @param undoEditViewModel  the view model that holds the undo result
   * @param undoEditController the controller called on Undo
   */
  public void setUndoEdit(UndoEditViewModel undoEditViewModel,
                          UndoEditController undoEditController) {
    this.undoEditViewModel = undoEditViewModel;
    this.undoEditController = undoEditController;
    undoEditViewModel.addListener(this::showUndoResult);
    undoButton.setEnabled(true);
  }

  /**
   * Sets what happens when the user presses Back.
   *
   * @param onBack the action to run
   */
  public void setOnBack(Runnable onBack) {
    this.onBack = onBack;
  }

  /**
   * Returns the name of this view in the card layout.
   *
   * @return the view name
   */
  public String getViewName() {
    return VIEW_NAME;
  }

  /**
   * Copies the form into the state, then sends it to the use case. The state
   * keeps what the user typed, so a failed save does not wipe the form.
   */
  private void save() {
    stopTableEditing();
    final EditSavedRecipeState state = editSavedRecipeViewModel.getState();
    state.setNotes(notesArea.getText());
    state.setServings((Integer) servingsSpinner.getValue());
    state.setIngredientNames(readColumn(NAME_COLUMN));
    state.setIngredientMeasures(readColumn(MEASURE_COLUMN));

    editSavedRecipeController.execute(state.getApiId(), state.getNotes(), state.getServings(),
        state.getIngredientNames(), state.getIngredientMeasures());
  }

  /**
   * Asks the Undo Edit use case to put back the recipe as it was before the
   * last save. Anything typed but not saved is dropped.
   */
  private void undo() {
    if (ingredientTable.isEditing()) {
      ingredientTable.getCellEditor().cancelCellEditing();
    }
    undoEditController.execute(editSavedRecipeViewModel.getState().getApiId());
  }

  private void showUndoResult() {
    final UndoEditState state = undoEditViewModel.getState();
    showMessage(state.getSuccessMessage(), state.getErrorMessage());
  }

  private void goBack() {
    if (ingredientTable.isEditing()) {
      ingredientTable.getCellEditor().cancelCellEditing();
    }
    onBack.run();
  }

  /**
   * Commits a cell the user is still typing in, so Save sees its value.
   */
  private void stopTableEditing() {
    if (ingredientTable.isEditing()) {
      ingredientTable.getCellEditor().stopCellEditing();
    }
  }

  private List<String> readColumn(int column) {
    final List<String> values = new ArrayList<>();
    for (int row = 0; row < ingredientTableModel.getRowCount(); row++) {
      final Object cell = ingredientTableModel.getValueAt(row, column);
      values.add(cell == null ? "" : cell.toString());
    }
    return values;
  }

  private void showIngredients(List<String> names, List<String> measures) {
    if (ingredientTable.isEditing()) {
      ingredientTable.getCellEditor().cancelCellEditing();
    }
    ingredientTableModel.setRowCount(0);
    for (int row = 0; row < names.size(); row++) {
      ingredientTableModel.addRow(new Object[] {names.get(row), measures.get(row)});
    }
  }

  private void showMessage(String successMessage, String errorMessage) {
    if (errorMessage != null) {
      messageLabel.setForeground(ERROR_COLOR);
      messageLabel.setText(errorMessage);
    } else if (successMessage != null) {
      messageLabel.setForeground(SUCCESS_COLOR);
      messageLabel.setText(successMessage);
    } else {
      messageLabel.setText(NO_MESSAGE);
    }
  }

  private void layOutComponents() {
    recipeNameLabel.setFont(recipeNameLabel.getFont().deriveFont(Font.BOLD, 20f));
    notesArea.setLineWrap(true);
    notesArea.setWrapStyleWord(true);
    ingredientTable.getTableHeader().setReorderingAllowed(false);

    final JPanel servingsRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
    servingsRow.add(new JLabel("Servings:"));
    servingsRow.add(servingsSpinner);

    final JPanel form = new JPanel();
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
    form.add(new JLabel("Notes:"));
    form.add(new JScrollPane(notesArea));
    form.add(servingsRow);
    form.add(new JLabel("Ingredients (double-click a cell to edit):"));
    form.add(new JScrollPane(ingredientTable));

    final JButton saveButton = new JButton("Save");
    saveButton.addActionListener(event -> save());
    final JButton backButton = new JButton("Back");
    backButton.addActionListener(event -> goBack());
    undoButton.setEnabled(false);
    undoButton.addActionListener(event -> undo());
    final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttons.add(backButton);
    buttons.add(undoButton);
    buttons.add(saveButton);

    final JPanel bottom = new JPanel(new BorderLayout());
    bottom.add(messageLabel, BorderLayout.NORTH);
    bottom.add(buttons, BorderLayout.SOUTH);

    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    add(recipeNameLabel, BorderLayout.NORTH);
    add(form, BorderLayout.CENTER);
    add(bottom, BorderLayout.SOUTH);
  }
}
