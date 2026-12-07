package uses.getOutfits;

import entity.User;
import uses.session.UserSession;

/** Interactor for the get-outfits use case, which lists the user's collections. */
public class GetOutfitsInteractor implements GetOutfitsInputBoundary {
  private final UserSession session;
  private final GetOutfitsOutputBoundary presenter;

  public GetOutfitsInteractor(UserSession session, GetOutfitsOutputBoundary presenter) {
    this.session = session;
    this.presenter = presenter;
  }

  public void execute() {
    User user = session.getCurrentUser();
    presenter.prepareSuccessView(new GetOutfitsOutputData(user.getOutfitNames()));
  }
}
