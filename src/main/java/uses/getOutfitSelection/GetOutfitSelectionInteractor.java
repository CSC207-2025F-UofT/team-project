package uses.getOutfitSelection;

import entity.User;

import java.util.HashMap;
import java.util.HashSet;

public class GetOutfitSelectionInteractor implements GetOutfitSelectionInputBoundary{
  private final User user;
  private final GetOutfitSelectionOutputBoundary presenter;

  public GetOutfitSelectionInteractor(User user, GetOutfitSelectionOutputBoundary presenter) {
    this.user = user;
    this.presenter = presenter;
  }

  public void execute(GetOutfitSelectionInputData input) {
    String productID = input.getProductID();
    HashMap<String, Boolean> outfits = new HashMap<>();
    HashSet<String> outfitNames = user.getOutfitNames();
    for (String outfitName : outfitNames) {
      outfits.put(outfitName, user.outfitContainsProduct(outfitName, productID));
    }
    presenter.prepareSuccessView(new GetOutfitSelectionOutputData(outfits, productID));
  }

}
