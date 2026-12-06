package uses.addOutfit;

import entity.User;
import uses.session.UserSession;

public class AddOutfitInteractor implements  AddOutfitInputBoundary{
  private final UserSession session;
  private final AddOutfitOutputBoundary presenter;

  public AddOutfitInteractor(UserSession session, AddOutfitOutputBoundary presenter) {
    this.session = session;
    this.presenter = presenter;
  }

  public void execute(AddOutfitInputData input) {
    User user = session.getCurrentUser();
    String outfitName = input.getOutfitName();
    try {
      user.addOutfit(outfitName);
      presenter.prepareSuccessView();
    } catch (IllegalArgumentException e) {
      presenter.prepareFailView(e.getMessage());
    }
  }
}
