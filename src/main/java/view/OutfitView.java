package view;

import adapters.browse.ProductCard;
import adapters.outfit.OutfitState;
import adapters.outfit.OutfitViewModel;
import adapters.outfit.addOutfit.AddOutfitController;
import adapters.outfit.getOutfitProducts.GetOutfitProductsController;
import adapters.outfit.getOutfits.GetOutfitsController;
import adapters.outfit.removeOutfit.RemoveOutfitController;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Set;

public class OutfitView extends JPanel implements PropertyChangeListener {
  private static final String LIST_CARD = "list";
  private static final String PRODUCTS_CARD = "products";
  // Name of the built-in outfit, which cannot be removed.
  private static final String SAVED = "Saved";
  private static final int COLUMN_COUNT = 4;

  private final OutfitViewModel viewModel;
  private final AddOutfitController addOutfitController;
  private final RemoveOutfitController removeOutfitController;
  private final GetOutfitsController getOutfitsController;
  private final GetOutfitProductsController getOutfitProductsController;

  private final CardLayout cards = new CardLayout();
  private final JPanel body = new JPanel(cards);
  private final JPanel listPanel = new JPanel();
  private final JPanel productsPanel = new JPanel();
  private final JPanel[] productColumns = new JPanel[COLUMN_COUNT];
  private final JLabel emptyProductsLabel = new JLabel("No products in this outfit yet.");
  private final JLabel productsTitle = new JLabel();
  private final JTextField nameField = new JTextField(15);

  public OutfitView(OutfitViewModel viewModel, AddOutfitController addOutfitController,
                    RemoveOutfitController removeOutfitController, GetOutfitsController getOutfitsController,
                    GetOutfitProductsController getOutfitProductsController) {
    this.viewModel = viewModel;
    this.addOutfitController = addOutfitController;
    this.removeOutfitController = removeOutfitController;
    this.getOutfitsController = getOutfitsController;
    this.getOutfitProductsController = getOutfitProductsController;
    viewModel.addPropertyChangeListener(this);

    JButton addButton = new JButton(OutfitViewModel.ADD_BUTTON_LABEL);
    addButton.addActionListener(e -> {
      addOutfitController.execute(nameField.getText().trim());
      if (viewModel.getState().getError() == null) {
        nameField.setText("");
        getOutfitsController.execute();   // refresh the list
      }
    });

    JButton backButton = new JButton(OutfitViewModel.BACK_BUTTON_LABEL);
    backButton.addActionListener(e -> getOutfitsController.execute());

    // List card: add row on top, outfits underneath.
    listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
    JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
    addRow.add(nameField);
    addRow.add(addButton);
    JPanel listCard = new JPanel(new BorderLayout());
    listCard.add(addRow, BorderLayout.NORTH);
    listCard.add(new JScrollPane(listPanel), BorderLayout.CENTER);

    // Products card: back button and outfit name on top, products underneath in columns,
    // laid out like the browse page.
    JPanel columnsPanel = new JPanel();
    columnsPanel.setLayout(new BoxLayout(columnsPanel, BoxLayout.X_AXIS));
    for (int index = 0; index < COLUMN_COUNT; index++) {
      productColumns[index] = new JPanel();
      productColumns[index].setLayout(new BoxLayout(productColumns[index], BoxLayout.Y_AXIS));
      productColumns[index].setAlignmentY(TOP_ALIGNMENT);
      productColumns[index].setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
      columnsPanel.add(productColumns[index]);
    }
    emptyProductsLabel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
    productsPanel.setLayout(new BorderLayout());
    productsPanel.add(emptyProductsLabel, BorderLayout.NORTH);
    productsPanel.add(columnsPanel, BorderLayout.CENTER);
    productsTitle.setFont(productsTitle.getFont().deriveFont(Font.BOLD, 16f));
    JPanel productsHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
    productsHeader.add(backButton);
    productsHeader.add(productsTitle);
    JPanel productsCard = new JPanel(new BorderLayout());
    productsCard.add(productsHeader, BorderLayout.NORTH);
    JPanel productsTop = new JPanel(new BorderLayout());
    productsTop.add(productsPanel, BorderLayout.NORTH);   // keeps cards at the top
    JScrollPane productsScroll = new JScrollPane(productsTop);
    productsScroll.getVerticalScrollBar().setUnitIncrement(16);
    productsCard.add(productsScroll, BorderLayout.CENTER);

    body.add(listCard, LIST_CARD);
    body.add(productsCard, PRODUCTS_CARD);

    JLabel title = new JLabel(OutfitViewModel.TITLE_LABEL, SwingConstants.CENTER);
    title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
    title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    setLayout(new BorderLayout());
    add(title, BorderLayout.NORTH);
    add(body, BorderLayout.CENTER);
  }

  /** Loads the outfit list. Call this whenever the outfit screen becomes the active view. */
  public void load() {
    getOutfitsController.execute();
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
      JButton openButton = new JButton(name);
      openButton.addActionListener(e -> getOutfitProductsController.execute(name));

      JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
      row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height + 20));
      row.add(openButton);

      if (!name.equals(SAVED)) {
        JButton removeButton = new JButton(OutfitViewModel.REMOVE_BUTTON_LABEL);
        removeButton.addActionListener(e -> {
          removeOutfitController.execute(name);
          if (viewModel.getState().getError() == null) {
            getOutfitsController.execute();   // refresh the list
          }
        });
        row.add(removeButton);
      }
      listPanel.add(row);
    }
    listPanel.revalidate();
    listPanel.repaint();
  }

  private void rebuildProducts(List<ProductCard> products) {
    for (JPanel column : productColumns) {
      column.removeAll();
    }
    emptyProductsLabel.setVisible(products.isEmpty());
    double displayScale = ProductCardPanel.displayScale(this);
    for (int index = 0; index < products.size(); index++) {
      JPanel column = productColumns[index % COLUMN_COUNT];
      // No product details page yet, so clicking a card does nothing.
      JPanel card = ProductCardPanel.create(products.get(index), displayScale, productId -> { },
              () -> { });
      // Otherwise a column with fewer cards stretches its cards to match the tallest column.
      card.setMaximumSize(new Dimension(ProductCardPanel.CARD_WIDTH, card.getPreferredSize().height));
      column.add(card);
      column.add(Box.createVerticalStrut(16));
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