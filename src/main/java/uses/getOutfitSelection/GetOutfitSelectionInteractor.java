package uses.getOutfitSelection;

import entity.User;
import uses.session.UserSession;

import java.util.HashMap;
import java.util.HashSet;

/**
 * Interactor for the get-outfit-selection use case, which lists the user's collections and which of
 * them hold a given product.
 */
public class GetOutfitSelectionInteractor implements GetOutfitSelectionInputBoundary {
  private final UserSession session;
  private final GetOutfitSelectionOutputBoundary presenter;

  public GetOutfitSelectionInteractor(UserSession session, GetOutfitSelectionOutputBoundary presenter) {
    this.session = session;
    this.presenter = presenter;
  }

  public void execute(GetOutfitSelectionInputData input) {
    User user = session.getCurrentUser();
    String productID = input.getProductID();
    HashMap<String, Boolean> outfits = new HashMap<>();
    HashSet<String> outfitNames = user.getOutfitNames();
    for (String outfitName : outfitNames) {
      outfits.put(outfitName, user.outfitContainsProduct(outfitName, productID));
    }
    presenter.prepareSuccessView(new GetOutfitSelectionOutputData(outfits, productID));
  }

}
