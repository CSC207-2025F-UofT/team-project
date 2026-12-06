package uses.getOutfits;

import entity.User;

public class GetOutfitsInteractor implements GetOutfitsInputBoundary{
  private final User user;
  private final GetOutfitsOutputBoundary presenter;

  public GetOutfitsInteractor(User user, GetOutfitsOutputBoundary presenter) {
    this.user = user;
    this.presenter = presenter;
  }

  public void execute() {
    presenter.prepareSuccessView(new GetOutfitsOutputData(user.getOutfitNames()));
  }
}
