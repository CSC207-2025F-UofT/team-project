package uses.getOutfitSelection;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static uses.session.TestSessions.loggedIn;
import static entity.TestProducts.product;
import static entity.TestProducts.products;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetOutfitSelectionInteractorTest {

  private final RecordingOutput output = new RecordingOutput();

  @Test
  void newUserHasOnlySavedMarkedFalse() {
    User user = new UserFactory().register("alice", "abc");

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("p1"));

    assertNotNull(output.data);
    assertEquals(Map.of("Saved", false), output.data.getOutfits());
  }

  @Test
  void savedProductIsMarkedTrueInSaved() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p1"));

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("p1"));

    assertEquals(Map.of("Saved", true), output.data.getOutfits());
  }

  @Test
  void productInCustomOutfitIsMarkedTrueOnlyThere() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    user.addProductToOutfit("Summer", product("p1"));

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("p1"));

    assertEquals(Map.of("Saved", false, "Summer", true, "Winter", false),
            output.data.getOutfits());
  }

  @Test
  void productInMultipleOutfitsIsMarkedTrueInEach() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    user.saveProduct(product("p1"));
    user.addProductToOutfit("Summer", product("p1"));

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("p1"));

    assertEquals(Map.of("Saved", true, "Summer", true, "Winter", false),
            output.data.getOutfits());
  }

  @Test
  void productInNoOutfitIsMarkedFalseEverywhere() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("other"));
    user.saveProduct(product("other2"));

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("p1"));

    assertEquals(Map.of("Saved", false, "Summer", false), output.data.getOutfits());
  }

  @Test
  void containsEveryOutfitNameAsKey() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Work");

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("p1"));

    assertEquals(Set.of("Saved", "Summer", "Work"), output.data.getOutfits().keySet());
  }

  @Test
  void worksForUserReconstitutedFromStoredData() {
    User user = new UserFactory().reconstitute("bob", "pw",
            Map.of("Party", products("a", "b"), "Saved", products("c")));

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("a"));

    assertEquals(Map.of("Party", true, "Saved", false), output.data.getOutfits());
  }

  @Test
  void differentProductsGiveDifferentSelections() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));
    user.saveProduct(product("p2"));
    GetOutfitSelectionInteractor interactor = new GetOutfitSelectionInteractor(loggedIn(user), output);

    interactor.execute(new GetOutfitSelectionInputData("p1"));
    assertEquals(Map.of("Saved", false, "Summer", true), output.data.getOutfits());

    interactor.execute(new GetOutfitSelectionInputData("p2"));
    assertEquals(Map.of("Saved", true, "Summer", false), output.data.getOutfits());
  }

  @Test
  void reflectsChangesMadeBetweenCalls() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    GetOutfitSelectionInteractor interactor = new GetOutfitSelectionInteractor(loggedIn(user), output);
    GetOutfitSelectionInputData input = new GetOutfitSelectionInputData("p1");

    interactor.execute(input);
    assertFalse(output.data.getOutfits().get("Summer"));

    user.addProductToOutfit("Summer", product("p1"));
    interactor.execute(input);
    assertTrue(output.data.getOutfits().get("Summer"));

    user.removeProductFromOutfit("Summer", "p1");
    interactor.execute(input);
    assertFalse(output.data.getOutfits().get("Summer"));
  }

  @Test
  void reflectsOutfitsAddedAndRemovedBetweenCalls() {
    User user = new UserFactory().register("alice", "abc");
    GetOutfitSelectionInteractor interactor = new GetOutfitSelectionInteractor(loggedIn(user), output);
    GetOutfitSelectionInputData input = new GetOutfitSelectionInputData("p1");

    interactor.execute(input);
    assertEquals(Set.of("Saved"), output.data.getOutfits().keySet());

    user.addOutfit("Summer");
    interactor.execute(input);
    assertEquals(Set.of("Saved", "Summer"), output.data.getOutfits().keySet());

    user.removeOutfit("Summer");
    interactor.execute(input);
    assertEquals(Set.of("Saved"), output.data.getOutfits().keySet());
  }

  @Test
  void presenterIsCalledExactlyOncePerExecute() {
    User user = new UserFactory().register("alice", "abc");

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("p1"));

    assertEquals(1, output.calls);
  }

  @Test
  void mutatingReturnedMapDoesNotChangeUser() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new GetOutfitSelectionInteractor(loggedIn(user), output).execute(new GetOutfitSelectionInputData("p1"));
    output.data.getOutfits().put("Hacked", true);
    output.data.getOutfits().put("Summer", true);

    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
    assertFalse(user.outfitContainsProduct("Summer", "p1"));
  }

  @Test
  void inputDataExposesProductId() {
    assertEquals("p1", new GetOutfitSelectionInputData("p1").getProductID());
  }

  @Test
  void outputDataExposesOutfits() {
    Map<String, Boolean> outfits = Map.of(User.SAVED, true);
    assertEquals(outfits, new GetOutfitSelectionOutputData(outfits, User.SAVED).getOutfits());
  }

  private static final class RecordingOutput implements GetOutfitSelectionOutputBoundary {
    GetOutfitSelectionOutputData data;
    int calls;

    @Override
    public void prepareSuccessView(GetOutfitSelectionOutputData output) {
      this.data = output;
      this.calls++;
    }
  }
}
