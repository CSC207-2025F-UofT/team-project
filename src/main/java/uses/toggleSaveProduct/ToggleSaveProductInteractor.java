package uses.toggleSaveProduct;

import entity.Product;
import entity.User;
import uses.session.UserSession;

import java.util.Optional;

public class ToggleSaveProductInteractor implements ToggleSaveProductInputBoundary {
  static final String PRODUCT_NOT_FOUND = "This item is no longer available.";
  static final String LOOKUP_FAILED = "Could not save this item. Please try again.";

  private final UserSession session;
  private final ToggleSaveProductDataAccessInterface dataAccess;
  private final ToggleSaveProductOutputBoundary presenter;

  public ToggleSaveProductInteractor(UserSession session, ToggleSaveProductDataAccessInterface dataAccess,
                                     ToggleSaveProductOutputBoundary presenter) {
    this.session = session;
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(ToggleSaveProductInputData input) {
    User user = session.getCurrentUser();
    String productID = input.getProductID();
    if (user.productIsSaved(productID)) {
      user.unsaveProduct(productID);
      presenter.prepareSuccessView();
      return;
    }

    Optional<Product> product;
    try {
      product = dataAccess.findProductById(productID);
    } catch (RuntimeException e) {
      presenter.prepareFailView(LOOKUP_FAILED);
      return;
    }
    if (product.isEmpty()) {
      presenter.prepareFailView(PRODUCT_NOT_FOUND);
      return;
    }
    user.saveProduct(product.get());
    presenter.prepareSuccessView();
  }
}
