package uses.saveOutfitSelection;

import entity.Product;
import entity.User;
import uses.session.UserSession;

import java.util.Map;
import java.util.Optional;

/**
 * Interactor for the save-outfit-selection use case, which puts a product into the ticked
 * collections and takes it out of the others.
 */
public class SaveOutfitSelectionInteractor implements SaveOutfitSelectionInputBoundary {
  static final String PRODUCT_NOT_FOUND = "This item is no longer available.";
  static final String LOOKUP_FAILED = "Could not update your collections. Please try again.";

  private final UserSession session;
  private final SaveOutfitSelectionDataAccessInterface dataAccess;
  private final SaveOutfitSelectionOutputBoundary presenter;

  public SaveOutfitSelectionInteractor(UserSession session,
                                       SaveOutfitSelectionDataAccessInterface dataAccess,
                                       SaveOutfitSelectionOutputBoundary presenter) {
    this.session = session;
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(SaveOutfitSelectionInputData input) {
    User user = session.getCurrentUser();
    Map<String, Boolean> outfitSelection = input.getOutfitSelection();
    String productID = input.getProductID();

    // Look the product up once, and only if it is being added somewhere.
    Product product = null;
    if (outfitSelection.containsValue(Boolean.TRUE)) {
      Optional<Product> found;
      try {
        found = dataAccess.findProductById(productID);
      } catch (RuntimeException e) {
        presenter.prepareFailView(LOOKUP_FAILED);
        return;
      }
      if (found.isEmpty()) {
        presenter.prepareFailView(PRODUCT_NOT_FOUND);
        return;
      }
      product = found.get();
    }

    for (Map.Entry<String, Boolean> entry : outfitSelection.entrySet()) {
      if (Boolean.TRUE.equals(entry.getValue())) {
        user.addProductToOutfit(entry.getKey(), product);
      } else {
        user.removeProductFromOutfit(entry.getKey(), productID);
      }
    }
    presenter.prepareSuccessView();
  }
}
