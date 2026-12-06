package uses.getOutfitProducts;

import entity.User;
import uses.getOutfitSelection.GetOutfitSelectionInputBoundary;
import uses.getOutfitSelection.GetOutfitSelectionOutputBoundary;

import java.util.HashSet;
import java.util.Set;

public class GetOutfitProductsInteractor implements GetOutfitProductsInputBoundary {
  private final User user;
  private final GetOutfitProductsOutputBoundary presenter;

  public GetOutfitProductsInteractor(User user, GetOutfitProductsOutputBoundary presenter) {
    this.user = user;
    this.presenter = presenter;
  }

  public void execute(GetOutfitProductsInputData input) {
    presenter.prepareSuccessView(new GetOutfitProductsOutputData(
            user.getOutfitItemIds(input.getOutfitName()), input.getOutfitName()));
  }
}
