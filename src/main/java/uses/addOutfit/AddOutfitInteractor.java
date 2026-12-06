package uses.addOutfit;

import entity.User;

public class AddOutfitInteractor implements  AddOutfitInputBoundary{
  private final User user;
  private final AddOutfitOutputBoundary presenter;

  public AddOutfitInteractor(User user, AddOutfitOutputBoundary presenter) {
    this.user = user;
    this.presenter = presenter;
  }

  public void execute(AddOutfitInputData input) {
    String outfitName = input.getOutfitName();
    try {
      user.addOutfit(outfitName);
      presenter.prepareSuccessView();
    } catch (IllegalArgumentException e) {
      presenter.prepareFailView(e.getMessage());
    }
  }
}
