package view;

import adapters.browse.ProductCard;
import adapters.outfit.OutfitState;
import adapters.outfit.OutfitViewModel;
import adapters.outfit.addOutfit.AddOutfitController;
import adapters.outfit.getOutfitProducts.GetOutfitProductsController;
import adapters.outfit.getOutfits.GetOutfitsController;
import adapters.outfit.removeOutfit.RemoveOutfitController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** The My Collections page: the list of collections, and the products in the one opened. */
public class OutfitView extends JPanel implements PropertyChangeListener {
  private static final String LIST_CARD = "list";
  private static final String PRODUCTS_CARD = "products";
  // Name of the built-in outfit, which cannot be removed.
  private static final String SAVED = "Saved";

  private final OutfitViewModel viewModel;
  private final AddOutfitController addOutfitController;
  private final RemoveOutfitController removeOutfitController;
  private final GetOutfitsController getOutfitsController;
  private final GetOutfitProductsController getOutfitProductsController;

  private final CardLayout cards = new CardLayout();
  private final JPanel body = new JPanel(cards);
  private final JPanel listPanel = new JPanel();
  private final JPanel productsPanel = new JPanel();
  private final JPanel productsGrid = ProductCardPanel.createGrid();
  private final JLabel emptyProductsLabel = Theme.caption("No products in this collection yet.");
  private final JLabel productsTitle = Theme.heading("");
  private final JTextField nameField = Theme.field(new HintTextField("New collection name", 18));
  private Consumer<String> onProductSelected = productId -> { };

  public OutfitView(OutfitViewModel viewModel, AddOutfitController addOutfitController,
                    RemoveOutfitController removeOutfitController, GetOutfitsController getOutfitsController,
                    GetOutfitProductsController getOutfitProductsController) {
    this.viewModel = viewModel;
    this.addOutfitController = addOutfitController;
    this.removeOutfitController = removeOutfitController;
    this.getOutfitsController = getOutfitsController;
    this.getOutfitProductsController = getOutfitProductsController;
    viewModel.addPropertyChangeListener(this);

    JButton addButton = Theme.primaryButton(OutfitViewModel.ADD_BUTTON_LABEL);
    nameField.addActionListener(e -> addButton.doClick());
    addButton.addActionListener(e -> {
      addOutfitController.execute(nameField.getText().trim());
      if (viewModel.getState().getError() == null) {
        nameField.setText("");
        getOutfitsController.execute();   // refresh the list
      }
    });

    JButton backButton = Theme.ghostButton("\u2190 " + OutfitViewModel.BACK_BUTTON_LABEL);
    backButton.addActionListener(e -> getOutfitsController.execute());

    // List card: add row on top, outfits underneath.
    listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
    listPanel.setBorder(BorderFactory.createEmptyBorder(4, 24, 24, 24));
    JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    addRow.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
    addRow.add(nameField);
    addRow.add(addButton);
    JPanel listTop = new JPanel(new BorderLayout());
    listTop.add(listPanel, BorderLayout.NORTH);   // keeps rows at the top
    JPanel listCard = new JPanel(new BorderLayout());
    listCard.add(addRow, BorderLayout.NORTH);
    listCard.add(Theme.flatScroll(new JScrollPane(listTop)), BorderLayout.CENTER);

    // Products card: back button and collection name on top, products underneath in a grid,
    // laid out like the browse page.
    productsGrid.setBorder(BorderFactory.createEmptyBorder(8, 0, 30, 0));
    emptyProductsLabel.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
    productsPanel.setLayout(new BorderLayout());
    productsPanel.add(emptyProductsLabel, BorderLayout.NORTH);
    productsPanel.add(productsGrid, BorderLayout.CENTER);
    JPanel productsHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    productsHeader.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 16));
    productsHeader.add(backButton);
    productsHeader.add(productsTitle);
    JPanel productsCard = new JPanel(new BorderLayout());
    productsCard.add(productsHeader, BorderLayout.NORTH);
    JPanel productsTop = new JPanel(new BorderLayout());
    productsTop.add(productsPanel, BorderLayout.NORTH);   // keeps cards at the top
    JScrollPane productsScroll = Theme.flatScroll(new JScrollPane(productsTop));
    productsCard.add(productsScroll, BorderLayout.CENTER);

    body.add(listCard, LIST_CARD);
    body.add(productsCard, PRODUCTS_CARD);

    JLabel title = Theme.title(OutfitViewModel.TITLE_LABEL);
    title.setBorder(BorderFactory.createEmptyBorder(22, 24, 14, 24));

    setLayout(new BorderLayout());
    add(title, BorderLayout.NORTH);
    add(body, BorderLayout.CENTER);
  }

  /** Loads the outfit list. Call this whenever the outfit screen becomes the active view. */
  public void load() {
    getOutfitsController.execute();
  }

  /**
   * Sets what happens when a product card is clicked.
   *
   * @param onProductSelected called with the product ID; null to do nothing
   */
  public void setOnProductSelected(Consumer<String> onProductSelected) {
    this.onProductSelected = onProductSelected == null ? productId -> { } : onProductSelected;
  }

  /** Reloads the products of the outfit being shown, if any, for example after edits. */
  public void refreshProducts() {
    String selectedOutfit = viewModel.getState().getSelectedOutfit();
    if (selectedOutfit != null) {
      getOutfitProductsController.execute(selectedOutfit);
    }
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    OutfitState state = (OutfitState) evt.getNewValue();
    SwingUtilities.invokeLater(() -> showState(state));
  }

  private void showState(OutfitState state) {
    if (state.getError() != null) {
      JOptionPane.showMessageDialog(this, state.getError());
    }
    if (state.getSelectedOutfit() == null) {
      rebuildList(state.getOutfitNames());
      cards.show(body, LIST_CARD);
    } else {
      productsTitle.setText(state.getSelectedOutfit());
      rebuildProducts(state.getProducts());
      cards.show(body, PRODUCTS_CARD);
    }
  }

  private void rebuildList(Set<String> outfitNames) {
    listPanel.removeAll();
    for (String name : sortedWithSavedFirst(outfitNames)) {
      RoundedPanel row = new RoundedPanel(new BorderLayout(12, 0), Theme.RADIUS);
      row.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 10));
      row.setAlignmentX(LEFT_ALIGNMENT);

      JLabel nameLabel = new JLabel(name);
      nameLabel.setFont(Theme.font(Font.BOLD, 15));
      row.add(nameLabel, BorderLayout.CENTER);

      JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
      actions.setOpaque(false);
      JButton openButton = Theme.secondaryButton("Open");
      openButton.addActionListener(e -> getOutfitProductsController.execute(name));
      actions.add(openButton);

      if (!name.equals(SAVED)) {
        JButton removeButton = Theme.ghostButton(OutfitViewModel.REMOVE_BUTTON_LABEL);
        removeButton.addActionListener(e -> {
          removeOutfitController.execute(name);
          if (viewModel.getState().getError() == null) {
            getOutfitsController.execute();   // refresh the list
          }
        });
        actions.add(removeButton);
      }
      row.add(actions, BorderLayout.EAST);
      row.setMaximumSize(new Dimension(640, row.getPreferredSize().height));
      listPanel.add(row);
      listPanel.add(Box.createVerticalStrut(10));
    }
    listPanel.revalidate();
    listPanel.repaint();
  }

  private void rebuildProducts(List<ProductCard> products) {
    productsGrid.removeAll();
    emptyProductsLabel.setVisible(products.isEmpty());
    double displayScale = ProductCardPanel.displayScale(this);
    for (ProductCard product : products) {
      // Looked up on click, so a later setOnProductSelected also applies to existing cards.
      productsGrid.add(ProductCardPanel.create(product, displayScale,
              productId -> onProductSelected.accept(productId), () -> { }));
    }
    productsPanel.revalidate();
    productsPanel.repaint();
  }

  private static java.util.List<String> sortedWithSavedFirst(Set<String> names) {
    java.util.List<String> ordered = new java.util.ArrayList<>();
    if (names.contains(SAVED)) {
      ordered.add(SAVED);
    }
    names.stream().filter(n -> !n.equals(SAVED)).sorted().forEach(ordered::add);
    return ordered;
  }
}
