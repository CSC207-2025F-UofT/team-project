package uses.saveOutfitSelection;

import entity.User;

import java.util.Map;

public class SaveOutfitSelectionInteractor implements SaveOutfitSelectionInputBoundary {
  private final User user;
  private final SaveOutfitSelectionOutputBoundary presenter;

  public SaveOutfitSelectionInteractor(User user, SaveOutfitSelectionOutputBoundary presenter) {
    this.user = user;
    this.presenter = presenter;
  }

  public void execute(SaveOutfitSelectionInputData input) {
    Map<String, Boolean> addToOutfits = input.getOutfitSelection();
    String productID = input.getProductID();
    for (String outfit: addToOutfits.keySet()) {
      if (addToOutfits.get(outfit) == true) {
        user.addProductToOutfit(outfit, productID);
      }
      else {
        user.removeProductFromOutfit(outfit, productID);
      }
    }
    presenter.prepareSuccessView();
  }
}
