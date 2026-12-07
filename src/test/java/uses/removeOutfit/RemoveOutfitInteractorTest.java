package uses.removeOutfit;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static uses.session.TestSessions.loggedIn;
import static entity.TestProducts.product;
import static entity.TestProducts.products;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RemoveOutfitInteractorTest {

  private final RecordingOutput output = new RecordingOutput();

  @Test
  void removesExistingOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Summer"));

    assertEquals(Set.of("Saved"), user.getOutfitNames());
  }

  @Test
  void successCallsSuccessViewOnly() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Summer"));

    assertEquals(1, output.successCalls);
    assertEquals(0, output.failCalls);
    assertNull(output.failMessage);
  }

  @Test
  void removesOutfitTogetherWithItsProducts() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));
    user.addProductToOutfit("Summer", product("p2"));

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Summer"));

    assertEquals(Set.of("Saved"), user.getOutfitNames());
    assertEquals(1, output.successCalls);
  }

  @Test
  void removingOneOutfitLeavesOthersUntouched() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    user.addProductToOutfit("Winter", product("p1"));
    user.saveProduct(product("p2"));

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Summer"));

    assertEquals(Set.of("Saved", "Winter"), user.getOutfitNames());
    assertEquals(Set.of("p1"), user.getOutfitItemIds("Winter"));
    assertEquals(Set.of("p2"), user.getSavedItemIDs());
  }

  @Test
  void removingSavedOutfitFailsWithMessage() {
    User user = new UserFactory().register("alice", "abc");

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Saved"));

    assertEquals(1, output.failCalls);
    assertEquals("The Saved collection cannot be removed", output.failMessage);
    assertEquals(0, output.successCalls);
  }

  @Test
  void removingSavedOutfitKeepsSavedProducts() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p1"));
    user.addOutfit("Summer");

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Saved"));

    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
    assertEquals(Set.of("p1"), user.getSavedItemIDs());
  }

  @Test
  void removingUnknownOutfitFailsWithMessage() {
    User user = new UserFactory().register("alice", "abc");

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Nope"));

    assertEquals(1, output.failCalls);
    assertEquals("No such collection: Nope", output.failMessage);
    assertEquals(0, output.successCalls);
  }

  @Test
  void failedRemovalDoesNotChangeUser() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Nope"));

    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
    assertEquals(Set.of("p1"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void outfitNameIsCaseSensitive() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("summer"));

    assertEquals("No such collection: summer", output.failMessage);
    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
  }

  @Test
  void removingSameOutfitTwiceSucceedsThenFails() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    RemoveOutfitInteractor interactor = new RemoveOutfitInteractor(loggedIn(user), output);

    interactor.execute(new RemoveOutfitInputData("Summer"));
    interactor.execute(new RemoveOutfitInputData("Summer"));

    assertEquals(1, output.successCalls);
    assertEquals(1, output.failCalls);
    assertEquals("No such collection: Summer", output.failMessage);
  }

  @Test
  void canRemoveSeveralOutfitsInARow() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    user.addOutfit("Work");
    RemoveOutfitInteractor interactor = new RemoveOutfitInteractor(loggedIn(user), output);

    interactor.execute(new RemoveOutfitInputData("Summer"));
    interactor.execute(new RemoveOutfitInputData("Work"));

    assertEquals(Set.of("Saved", "Winter"), user.getOutfitNames());
    assertEquals(2, output.successCalls);
    assertEquals(0, output.failCalls);
  }

  @Test
  void removedOutfitCanBeAddedAgainEmpty() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Summer"));
    user.addOutfit("Summer");

    assertEquals(Set.of(), user.getOutfitItemIds("Summer"));
  }

  @Test
  void worksForUserReconstitutedFromStoredData() {
    User user = new UserFactory().reconstitute("bob", "pw",
            Map.of("Party", products("a"), "Saved", products("c")));

    new RemoveOutfitInteractor(loggedIn(user), output).execute(new RemoveOutfitInputData("Party"));

    assertEquals(Set.of("Saved"), user.getOutfitNames());
    assertEquals(Set.of("c"), user.getSavedItemIDs());
    assertEquals(1, output.successCalls);
  }

  @Test
  void failMessageIsReplacedByLaterFailure() {
    User user = new UserFactory().register("alice", "abc");
    RemoveOutfitInteractor interactor = new RemoveOutfitInteractor(loggedIn(user), output);

    interactor.execute(new RemoveOutfitInputData("Nope"));
    interactor.execute(new RemoveOutfitInputData("Saved"));

    assertEquals(2, output.failCalls);
    assertEquals("The Saved collection cannot be removed", output.failMessage);
  }

  @Test
  void inputDataExposesOutfitName() {
    assertEquals("Summer", new RemoveOutfitInputData("Summer").getOutfitName());
  }

  private static final class RecordingOutput implements RemoveOutfitOutputBoundary {
    int successCalls;
    int failCalls;
    String failMessage;

    @Override
    public void prepareSuccessView() {
      this.successCalls++;
    }

    @Override
    public void prepareFailView(String failMessage) {
      this.failCalls++;
      this.failMessage = failMessage;
    }
  }
}
