package uses.toggleSaveProduct;

import entity.User;

public class ToggleSaveProductInteractor implements ToggleSaveProductInputBoundary {
  private ToggleSaveProductOutputBoundary presenter;
  private User user;

  public ToggleSaveProductInteractor(User user, ToggleSaveProductOutputBoundary presenter) {
    this.user = user;
    this.presenter = presenter;
  }

  public void execute(ToggleSaveProductInputData input) {
    String productID = input.getProductID();
    if (user.productIsSaved(productID)) {
      user.unsaveProduct(productID);
    }
    else {
      user.saveProduct(productID);
    }
    presenter.prepareSuccessView();
  }
}
