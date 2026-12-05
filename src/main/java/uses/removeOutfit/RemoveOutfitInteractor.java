package uses.removeOutfit;

import entity.User;

public class RemoveOutfitInteractor implements RemoveOutfitInputBoundary{
  private final User user;
  private final RemoveOutfitOutputBoundary presenter;

  public RemoveOutfitInteractor(User user, RemoveOutfitOutputBoundary presenter) {
    this.user = user;
    this.presenter = presenter;
  }

  public void execute(RemoveOutfitInputData input) {
    String outfitName = input.getOutfitName();
    try {
      user.removeOutfit(outfitName);
      presenter.prepareSuccessView();
    } catch (IllegalArgumentException e) {
      presenter.prepareFailView(e.getMessage());
    }
  }
}
