package view;

import interface_adapter.grocery_list.CheckOffGroceryItemController;
import interface_adapter.grocery_list.GenerateGroceryListController;
import interface_adapter.grocery_list.GroceryListItem;
import interface_adapter.grocery_list.GroceryListState;
import interface_adapter.grocery_list.GroceryListViewModel;
import interface_adapter.grocery_list.GroceryListViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

/**
 * The grocery list screen: a button that generates the list from the weekly
 * plan, and a table with each ingredient once alongside all of its measures
 * and a checkbox to tick it off as bought.
 *
 * <p>The list is a saved snapshot. It does not change when the meal plan
 * changes, so a hint under the button tells the user to generate it again.</p>
 */
public class GroceryListView extends JPanel implements GroceryListViewModelListener {

  private static final String TITLE = "Grocery List";
  private static final String EMPTY_MESSAGE =
      "Press Generate to make a list from your weekly plan.";
  private static final String REGENERATE_HINT =
      "Changed your meal plan? Press Generate again to update this list.";
  private static final Color ERROR_COLOR = new Color(176, 0, 32);
  private static final int BOUGHT_COLUMN = 0;
  private static final int INGREDIENT_COLUMN = 1;

  private final GroceryListViewModel viewModel;
  private final GenerateGroceryListController controller;
  private final CheckOffGroceryItemController checkOffController;

  private final DefaultTableModel tableModel;
  private final JLabel messageLabel = new JLabel(EMPTY_MESSAGE, SwingConstants.CENTER);
  // True while stateChanged refills the table, so those edits are not sent as ticks.
  private boolean refreshing;

  /**
   * Creates the grocery list screen. The table stays empty until the user
   * generates a list.
   *
   * @param viewModel          where the screen's state comes from
   * @param controller         called when the user asks for a grocery list
   * @param checkOffController called when the user ticks or unticks an item
   */
  public GroceryListView(GroceryListViewModel viewModel,
                         GenerateGroceryListController controller,
                         CheckOffGroceryItemController checkOffController) {
    this.viewModel = viewModel;
    this.controller = controller;
    this.checkOffController = checkOffController;

    tableModel = new DefaultTableModel(new Object[] {"Bought", "Ingredient", "Measures"}, 0) {
      @Override
      public Class<?> getColumnClass(int column) {
        return column == BOUGHT_COLUMN ? Boolean.class : String.class;
      }

      @Override
      public boolean isCellEditable(int row, int column) {
        return column == BOUGHT_COLUMN;
      }
    };
    tableModel.addTableModelListener(this::sendTick);

    layOutComponents();
    viewModel.addListener(this);
  }

  /**
   * Shows the current list and, if the last request failed, its error.
   */
  @Override
  public void stateChanged() {
    final GroceryListState state = viewModel.getState();
    refreshing = true;
    tableModel.setRowCount(0);
    for (GroceryListItem item : state.getItems()) {
      tableModel.addRow(
          new Object[] {item.isChecked(), item.getIngredientName(), item.getMeasures()});
    }
    refreshing = false;

    if (state.getErrorMessage() != null) {
      messageLabel.setForeground(ERROR_COLOR);
      messageLabel.setText(state.getErrorMessage());
    } else {
      messageLabel.setForeground(null);
      messageLabel.setText(state.getItems().isEmpty() ? EMPTY_MESSAGE : itemCount(state));
    }
  }

  /**
   * Returns the name of this view in the card layout.
   *
   * @return the view name
   */
  public String getViewName() {
    return GroceryListViewModel.VIEW_NAME;
  }

  private static String itemCount(GroceryListState state) {
    final int count = state.getItems().size();
    int bought = 0;
    for (GroceryListItem item : state.getItems()) {
      if (item.isChecked()) {
        bought++;
      }
    }
    return bought + " of " + (count == 1 ? "1 item" : count + " items") + " bought";
  }

  /**
   * Sends the user's tick or untick in the Bought column to the controller.
   * Runs after the table finishes its edit, because the presenter's update
   * refills the table.
   */
  private void sendTick(TableModelEvent event) {
    final int row = event.getFirstRow();
    if (refreshing || event.getType() != TableModelEvent.UPDATE
        || event.getColumn() != BOUGHT_COLUMN || row < 0 || row != event.getLastRow()) {
      return;
    }
    final String ingredientName = (String) tableModel.getValueAt(row, INGREDIENT_COLUMN);
    final boolean checked = Boolean.TRUE.equals(tableModel.getValueAt(row, BOUGHT_COLUMN));
    SwingUtilities.invokeLater(() -> checkOffController.execute(ingredientName, checked));
  }

  private void layOutComponents() {
    final JLabel titleLabel = new JLabel(TITLE, SwingConstants.CENTER);
    titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 20f));

    final JButton generateButton = new JButton("Generate grocery list");
    generateButton.addActionListener(event -> controller.execute());
    final JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonRow.add(generateButton);

    final JLabel hintLabel = new JLabel(REGENERATE_HINT, SwingConstants.CENTER);
    hintLabel.setForeground(Color.GRAY);
    hintLabel.setFont(hintLabel.getFont().deriveFont(Font.ITALIC));

    final JPanel top = new JPanel(new BorderLayout());
    top.add(titleLabel, BorderLayout.NORTH);
    top.add(buttonRow, BorderLayout.CENTER);
    top.add(hintLabel, BorderLayout.SOUTH);

    final JTable table = new JTable(tableModel);
    table.setRowHeight(24);
    table.getTableHeader().setReorderingAllowed(false);
    table.getColumnModel().getColumn(BOUGHT_COLUMN).setMaxWidth(70);

    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    add(top, BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(messageLabel, BorderLayout.SOUTH);
  }
}
