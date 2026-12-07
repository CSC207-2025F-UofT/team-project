package view;

import interface_adapter.view_saved_recipes.ViewSavedRecipesController;
import interface_adapter.view_saved_recipes.ViewSavedRecipesState;
import interface_adapter.view_saved_recipes.ViewSavedRecipesViewModel;
import interface_adapter.view_saved_recipes.ViewSavedRecipesViewModelListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

/**
 * Lists the names of the saved recipes, or a message when there are none. Reloads each time it is
 * shown. Edit and View pass the selected recipe's apiId to the hooks set with {@link
 * #setOnEditRecipe(Consumer)} and {@link #setOnViewRecipe(Consumer)}.
 */
public class SavedRecipesView extends JPanel implements ViewSavedRecipesViewModelListener {

  private static final String TITLE = "Saved Recipes";
  private static final String NO_MESSAGE = " ";

  private final ViewSavedRecipesViewModel viewSavedRecipesViewModel;
  private final ViewSavedRecipesController viewSavedRecipesController;

  private final DefaultListModel<String> nameListModel = new DefaultListModel<>();
  private final JList<String> nameList = new JList<>(nameListModel);
  private final JButton editButton = new JButton("Edit");
  private final JButton viewButton = new JButton("View");
  private final JLabel messageLabel = new JLabel(NO_MESSAGE, SwingConstants.CENTER);

  private Consumer<String> onEditRecipe = apiId -> {};
  private Consumer<String> onViewRecipe = apiId -> {};

  /**
   * Creates the view. It stays empty until it is shown.
   *
   * @param viewSavedRecipesViewModel the view model that holds the list
   * @param viewSavedRecipesController the controller called each time the view is shown
   */
  public SavedRecipesView(
      ViewSavedRecipesViewModel viewSavedRecipesViewModel,
      ViewSavedRecipesController viewSavedRecipesController) {
    this.viewSavedRecipesViewModel = viewSavedRecipesViewModel;
    this.viewSavedRecipesController = viewSavedRecipesController;

    layOutComponents();
    enableButtonsOnlyWithSelection();
    reloadWhenShown();
    viewSavedRecipesViewModel.addListener(this);
  }

  /** Shows the current names and message. */
  @Override
  public void stateChanged() {
    final ViewSavedRecipesState state = viewSavedRecipesViewModel.getState();
    nameListModel.clear();
    for (String name : state.getRecipeNames()) {
      nameListModel.addElement(name);
    }
    messageLabel.setText(state.getMessage() == null ? NO_MESSAGE : state.getMessage());
  }

  /**
   * Sets what happens when the user presses Edit.
   *
   * @param apiIdHandler receives the apiId of the selected recipe
   */
  public void setOnEditRecipe(Consumer<String> apiIdHandler) {
    this.onEditRecipe = apiIdHandler;
  }

  /**
   * Sets what happens when the user presses View.
   *
   * @param apiIdHandler receives the apiId of the selected recipe
   */
  public void setOnViewRecipe(Consumer<String> apiIdHandler) {
    this.onViewRecipe = apiIdHandler;
  }

  /**
   * Returns the name of this view in the card layout.
   *
   * @return the view name
   */
  public String getViewName() {
    return ViewSavedRecipesViewModel.VIEW_NAME;
  }

  /**
   * Passes the selected row's apiId to a hook. Does nothing if no row is selected. Row i of the
   * list is index i of the state's apiIds, because both come from the same state.
   *
   * @param apiIdHandler the hook that receives the apiId
   */
  private void passSelectedApiIdTo(Consumer<String> apiIdHandler) {
    final int selectedRow = nameList.getSelectedIndex();
    if (selectedRow < 0) {
      return;
    }
    final String apiId = viewSavedRecipesViewModel.getState().getRecipeApiIds().get(selectedRow);
    apiIdHandler.accept(apiId);
  }

  private void enableButtonsOnlyWithSelection() {
    editButton.setEnabled(false);
    viewButton.setEnabled(false);
    nameList.addListSelectionListener(
        event -> {
          final boolean rowSelected = nameList.getSelectedIndex() >= 0;
          editButton.setEnabled(rowSelected);
          viewButton.setEnabled(rowSelected);
        });
    // Read the hook field at click time, so a hook set after construction is used.
    editButton.addActionListener(event -> passSelectedApiIdTo(onEditRecipe));
    viewButton.addActionListener(event -> passSelectedApiIdTo(onViewRecipe));
  }

  private void reloadWhenShown() {
    addComponentListener(
        new ComponentAdapter() {
          @Override
          public void componentShown(ComponentEvent event) {
            viewSavedRecipesController.execute();
          }
        });
  }

  private void layOutComponents() {
    final JLabel titleLabel = new JLabel(TITLE, SwingConstants.CENTER);
    titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 20f));

    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    nameList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    buttons.add(viewButton);
    buttons.add(editButton);

    final JPanel bottom = new JPanel(new BorderLayout());
    bottom.add(messageLabel, BorderLayout.CENTER);
    bottom.add(buttons, BorderLayout.EAST);

    add(titleLabel, BorderLayout.NORTH);
    add(new JScrollPane(nameList), BorderLayout.CENTER);
    add(bottom, BorderLayout.SOUTH);
  }
}
