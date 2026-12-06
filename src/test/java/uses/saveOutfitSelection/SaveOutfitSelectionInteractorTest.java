package uses.saveOutfitSelection;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveOutfitSelectionInteractorTest {

  private final RecordingOutput output = new RecordingOutput();

  @Test
  void trueAddsProductToSavedOutfit() {
    User user = new UserFactory().register("alice", "abc");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Saved", true), "p1"));

    assertTrue(user.productIsSaved("p1"));
  }

  @Test
  void trueAddsProductToCustomOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Summer", true), "p1"));

    assertTrue(user.outfitContainsProduct("Summer", "p1"));
  }

  @Test
  void falseRemovesProductFromOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "p1");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Summer", false), "p1"));

    assertFalse(user.outfitContainsProduct("Summer", "p1"));
  }

  @Test
  void falseRemovesProductFromSavedOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct("p1");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Saved", false), "p1"));

    assertFalse(user.productIsSaved("p1"));
  }

  @Test
  void mixedSelectionAddsAndRemovesInOneCall() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    user.addProductToOutfit("Winter", "p1");

    Map<String, Boolean> selection = new HashMap<>();
    selection.put("Saved", true);
    selection.put("Summer", true);
    selection.put("Winter", false);

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(selection, "p1"));

    assertTrue(user.outfitContainsProduct("Saved", "p1"));
    assertTrue(user.outfitContainsProduct("Summer", "p1"));
    assertFalse(user.outfitContainsProduct("Winter", "p1"));
  }

  @Test
  void addingProductAlreadyInOutfitKeepsItOnce() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "p1");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Summer", true), "p1"));

    assertEquals(Set.of("p1"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void removingProductNotInOutfitChangesNothing() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "other");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Summer", false), "p1"));

    assertEquals(Set.of("other"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void outfitsNotInSelectionAreUntouched() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    user.addProductToOutfit("Winter", "p1");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Summer", true), "p1"));

    assertTrue(user.outfitContainsProduct("Winter", "p1"));
    assertFalse(user.productIsSaved("p1"));
  }

  @Test
  void otherProductsInOutfitAreUntouched() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "p1");
    user.addProductToOutfit("Summer", "p2");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Summer", false), "p1"));
    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Summer", true), "p3"));

    assertEquals(Set.of("p2", "p3"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void emptySelectionChangesNothingButStillSucceeds() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "p1");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of(), "p1"));

    assertEquals(Set.of("p1"), user.getOutfitItemIds("Summer"));
    assertEquals(1, output.calls);
  }

  @Test
  void laterSelectionOverridesEarlierOne() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    SaveOutfitSelectionInteractor interactor = new SaveOutfitSelectionInteractor(user, output);

    interactor.execute(new SaveOutfitSelectionInputData(Map.of("Summer", true), "p1"));
    assertTrue(user.outfitContainsProduct("Summer", "p1"));

    interactor.execute(new SaveOutfitSelectionInputData(Map.of("Summer", false), "p1"));
    assertFalse(user.outfitContainsProduct("Summer", "p1"));
  }

  @Test
  void worksForUserReconstitutedFromStoredData() {
    User user = new UserFactory().reconstitute("bob", "pw",
            Map.of("Party", Set.of("a"), "Saved", Set.of("c")));

    Map<String, Boolean> selection = new HashMap<>();
    selection.put("Party", false);
    selection.put("Saved", true);

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(selection, "a"));

    assertFalse(user.outfitContainsProduct("Party", "a"));
    assertTrue(user.outfitContainsProduct("Saved", "a"));
    assertTrue(user.outfitContainsProduct("Saved", "c"));
  }

  @Test
  void presenterIsCalledExactlyOncePerExecute() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new SaveOutfitSelectionInteractor(user, output)
            .execute(new SaveOutfitSelectionInputData(Map.of("Saved", true, "Summer", true), "p1"));

    assertEquals(1, output.calls);
  }

  @Test
  void inputDataExposesFields() {
    Map<String, Boolean> selection = Map.of("Saved", true);
    SaveOutfitSelectionInputData input = new SaveOutfitSelectionInputData(selection, "p1");

    assertEquals(selection, input.getOutfitSelection());
    assertEquals("p1", input.getProductID());
  }

  private static final class RecordingOutput implements SaveOutfitSelectionOutputBoundary {
    int calls;

    @Override
    public void prepareSuccessView() {
      this.calls++;
    }
  }
}