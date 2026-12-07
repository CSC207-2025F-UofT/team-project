package uses.removeOutfit;

import entity.User;
import uses.session.UserSession;

/** Interactor for the remove-outfit use case, which deletes one of the user's collections. */
public class RemoveOutfitInteractor implements RemoveOutfitInputBoundary {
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
