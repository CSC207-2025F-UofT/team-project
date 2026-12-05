package uses.toggleSaveProduct;

import entity.User;

public class ToggleSaveProductInputData {
  private String productID;

  public ToggleSaveProductInputData(String productID) {
    this.productID = productID;
  }

  public String getProductID() {
    return productID;
  }
}
