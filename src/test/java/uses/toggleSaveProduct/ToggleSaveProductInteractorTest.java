package uses.toggleSaveProduct;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToggleSaveProductInteractorTest {

  private final RecordingOutput output = new RecordingOutput();

  private static ToggleSaveProductInputData input(User user, String productID) {
    return new ToggleSaveProductInputData(productID);
  }

  @Test
  void unsavedProductBecomesSaved() {
    User user = new UserFactory().register("alice", "abc");

    new ToggleSaveProductInteractor(user, output).execute(input(user, "p1"));

    assertTrue(user.productIsSaved("p1"));
  }

  @Test
  void savedProductBecomesUnsaved() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct("p1");

    new ToggleSaveProductInteractor(user, output).execute(input(user, "p1"));

    assertFalse(user.productIsSaved("p1"));
  }

  @Test
  void togglingTwiceRestoresOriginalState() {
    User user = new UserFactory().register("alice", "abc");
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(user, output);

    interactor.execute(input(user, "p1"));
    assertTrue(user.productIsSaved("p1"));

    interactor.execute(input(user, "p1"));
    assertFalse(user.productIsSaved("p1"));
  }

  @Test
  void togglingThreeTimesLeavesProductSaved() {
    User user = new UserFactory().register("alice", "abc");
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(user, output);

    interactor.execute(input(user, "p1"));
    interactor.execute(input(user, "p1"));
    interactor.execute(input(user, "p1"));

    assertTrue(user.productIsSaved("p1"));
  }

  @Test
  void onlyTheToggledProductChanges() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct("p2");

    new ToggleSaveProductInteractor(user, output).execute(input(user, "p1"));

    assertEquals(Set.of("p1", "p2"), user.getSavedItemIDs());
  }

  @Test
  void unsavingLeavesOtherSavedProductsInPlace() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct("p1");
    user.saveProduct("p2");

    new ToggleSaveProductInteractor(user, output).execute(input(user, "p1"));

    assertEquals(Set.of("p2"), user.getSavedItemIDs());
  }

  @Test
  void togglingDifferentProductsIsIndependent() {
    User user = new UserFactory().register("alice", "abc");
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(user, output);

    interactor.execute(input(user, "p1"));
    interactor.execute(input(user, "p2"));
    interactor.execute(input(user, "p1"));

    assertFalse(user.productIsSaved("p1"));
    assertTrue(user.productIsSaved("p2"));
  }

  @Test
  void onlyAffectsSavedOutfitNotCustomOutfits() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "p1");

    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(user, output);

    interactor.execute(input(user, "p1"));
    assertTrue(user.productIsSaved("p1"));
    assertTrue(user.outfitContainsProduct("Summer", "p1"));

    interactor.execute(input(user, "p1"));
    assertFalse(user.productIsSaved("p1"));
    assertTrue(user.outfitContainsProduct("Summer", "p1"));
  }

  @Test
  void unsavingDoesNotRemoveFromCustomOutfitWhenSavedWasSetSeparately() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.saveProduct("p1");
    user.addProductToOutfit("Summer", "p1");

    new ToggleSaveProductInteractor(user, output).execute(input(user, "p1"));

    assertFalse(user.productIsSaved("p1"));
    assertEquals(Set.of("p1"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void worksForUserReconstitutedFromStoredData() {
    User user = new UserFactory().reconstitute("bob", "pw",
            Map.of("Saved", Set.of("a", "b"), "Party", Set.of("a")));
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(user, output);

    interactor.execute(input(user, "a"));
    interactor.execute(input(user, "c"));

    assertEquals(Set.of("b", "c"), user.getSavedItemIDs());
    assertEquals(Set.of("a"), user.getOutfitItemIds("Party"));
  }

  @Test
  void presenterIsCalledOncePerExecuteWhenSaving() {
    User user = new UserFactory().register("alice", "abc");

    new ToggleSaveProductInteractor(user, output).execute(input(user, "p1"));

    assertEquals(1, output.calls);
  }

  @Test
  void presenterIsCalledOncePerExecuteWhenUnsaving() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct("p1");

    new ToggleSaveProductInteractor(user, output).execute(input(user, "p1"));

    assertEquals(1, output.calls);
  }

  @Test
  void presenterCallCountGrowsWithEachToggle() {
    User user = new UserFactory().register("alice", "abc");
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(user, output);

    interactor.execute(input(user, "p1"));
    interactor.execute(input(user, "p1"));
    interactor.execute(input(user, "p2"));

    assertEquals(3, output.calls);
  }

  @Test
  void inputDataExposesProductId() {
    User user = new UserFactory().register("alice", "abc");
    assertEquals("p1", input(user, "p1").getProductID());
  }

  private static final class RecordingOutput implements ToggleSaveProductOutputBoundary {
    int calls;

    @Override
    public void prepareSuccessView() {
      this.calls++;
    }
  }
}