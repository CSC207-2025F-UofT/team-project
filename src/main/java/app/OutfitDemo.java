package app;

import adapters.ViewManagerModel;
import adapters.outfit.OutfitViewModel;
import adapters.outfit.addOutfit.AddOutfitController;
import adapters.outfit.addOutfit.AddOutfitPresenter;
import adapters.outfit.getOutfitProducts.GetOutfitProductsController;
import adapters.outfit.getOutfitProducts.GetOutfitProductsPresenter;
import adapters.outfit.getOutfits.GetOutfitsController;
import adapters.outfit.getOutfits.GetOutfitsPresenter;
import adapters.outfit.removeOutfit.RemoveOutfitController;
import adapters.outfit.removeOutfit.RemoveOutfitPresenter;
import adapters.outfitSelection.OutfitSelectionViewModel;
import adapters.outfitSelection.addOutfit.AddOutfitSelectionPresenter;
import adapters.outfitSelection.getOutfitSelection.GetOutfitSelectionController;
import adapters.outfitSelection.getOutfitSelection.GetOutfitSelectionPresenter;
import adapters.outfitSelection.saveOutfitSelection.SaveOutfitSelectionController;
import adapters.outfitSelection.saveOutfitSelection.SaveOutfitSelectionPresenter;
import entity.Product;
import entity.User;
import entity.UserFactory;
import uses.addOutfit.AddOutfitInteractor;
import uses.getOutfitProducts.GetOutfitProductsInteractor;
import uses.getOutfitSelection.GetOutfitSelectionInteractor;
import uses.getOutfits.GetOutfitsInteractor;
import uses.removeOutfit.RemoveOutfitInteractor;
import uses.saveOutfitSelection.SaveOutfitSelectionInteractor;
import uses.session.UserSession;
import view.OutfitSelectionDialog;
import view.OutfitView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Throwaway launcher to preview the outfit screens with fake data.
 * No database, login or environment variables needed. Delete once AppBuilder is wired.
 */
public class OutfitDemo {
  private static final String PRODUCTS_VIEW = "demoProducts";
  private static final List<String> FAKE_PRODUCTS =
          List.of("shirt-001", "shorts-002", "jacket-003", "boots-004", "hat-005");

  /** Makes products with only an ID set; enough for the outfit screens, which show IDs. */
  private static List<Product> fakeProducts(String... ids) {
    List<Product> products = new ArrayList<>();
    for (String id : ids) {
      products.add(Product.builder().id(id).build());
    }
    return products;
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(OutfitDemo::show);
  }

  private static void show() {
    // Fake user with a few outfits already filled in.
    User user = new UserFactory().reconstitute("demo", "pw", Map.of(
            "Saved", fakeProducts("shirt-001"),
            "Summer", fakeProducts("shirt-001", "shorts-002"),
            "Winter", fakeProducts("jacket-003", "boots-004"),
            "Work", fakeProducts()));
    UserSession session = new UserSession();
    session.logIn(user);

    ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(viewManagerModel);
    JFrame frame = new JFrame("Collection demo (fake data)");

    // Outfit screen, wired the way AppBuilder will do it.
    OutfitViewModel outfitVM = new OutfitViewModel();
    OutfitView outfitView = new OutfitView(outfitVM,
            new AddOutfitController(
                    new AddOutfitInteractor(session, new AddOutfitPresenter(outfitVM))),
            new RemoveOutfitController(
                    new RemoveOutfitInteractor(session, new RemoveOutfitPresenter(outfitVM))),
            new GetOutfitsController(
                    new GetOutfitsInteractor(session, new GetOutfitsPresenter(outfitVM))),
            new GetOutfitProductsController(
                    new GetOutfitProductsInteractor(session, new GetOutfitProductsPresenter(outfitVM))));

    // Selection dialog.
    OutfitSelectionViewModel selectionVM = new OutfitSelectionViewModel();
    OutfitSelectionDialog dialog = new OutfitSelectionDialog(frame, selectionVM,
            new GetOutfitSelectionController(
                    new GetOutfitSelectionInteractor(session, new GetOutfitSelectionPresenter(selectionVM))),
            new SaveOutfitSelectionController(
                    new SaveOutfitSelectionInteractor(session,
                            productID -> Optional.of(Product.builder().id(productID).build()),
                            new SaveOutfitSelectionPresenter(selectionVM))),
            new AddOutfitController(
                    new AddOutfitInteractor(session, new AddOutfitSelectionPresenter(selectionVM))));

    viewManager.addView(PRODUCTS_VIEW, productsPanel(user, dialog, () -> {
      viewManagerModel.setActiveView(OutfitViewModel.VIEW_NAME);
      viewManagerModel.firePropertyChanged();
      outfitView.load();
    }));
    viewManager.addView(OutfitViewModel.VIEW_NAME, withBackButton(outfitView, () -> {
      viewManagerModel.setActiveView(PRODUCTS_VIEW);
      viewManagerModel.firePropertyChanged();
    }));

    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(700, 550);
    frame.setContentPane(viewManager);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }

  /** Stand-in for the browse screen: a few fake products, each with an "add to outfit" button. */
  private static JPanel productsPanel(User user, OutfitSelectionDialog dialog, Runnable openOutfits) {
    JPanel panel = new JPanel(new BorderLayout());
    JButton myOutfits = new JButton("My Collections");
    myOutfits.addActionListener(e -> openOutfits.run());
    JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    top.add(myOutfits);
    panel.add(top, BorderLayout.NORTH);

    JPanel list = new JPanel();
    list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
    for (String productID : FAKE_PRODUCTS) {
      JLabel label = new JLabel();
      Runnable refresh = () -> label.setText(
              productID + (user.productIsSaved(productID) ? "   (saved)" : ""));
      refresh.run();

      JButton add = new JButton("Add to collection");
      add.addActionListener(e -> {
        dialog.open(productID);   // modal: returns once the dialog closes
        refresh.run();            // the Saved checkbox may have changed
      });

      JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
      row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
      row.add(add);
      row.add(label);
      list.add(row);
    }
    panel.add(new JScrollPane(list), BorderLayout.CENTER);
    return panel;
  }

  private static JPanel withBackButton(JComponent content, Runnable back) {
    JPanel panel = new JPanel(new BorderLayout());
    JButton button = new JButton("< Back to products");
    button.addActionListener(e -> back.run());
    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
    top.add(button);
    panel.add(top, BorderLayout.NORTH);
    panel.add(content, BorderLayout.CENTER);
    return panel;
  }
}