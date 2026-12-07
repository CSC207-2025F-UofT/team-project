package uses.removeOutfit;

import entity.User;
import uses.session.UserSession;

public class RemoveOutfitInteractor implements RemoveOutfitInputBoundary{
  private final UserSession session;
  private final RemoveOutfitOutputBoundary presenter;

  public RemoveOutfitInteractor(UserSession session, RemoveOutfitOutputBoundary presenter) {
    this.session = session;
    this.presenter = presenter;
  }

  public void execute(RemoveOutfitInputData input) {
    User user = session.getCurrentUser();
    String outfitName = input.getOutfitName();
    try {
      user.removeOutfit(outfitName);
      presenter.prepareSuccessView();
    } catch (IllegalArgumentException e) {
      presenter.prepareFailView(e.getMessage());
    }
  }
}
