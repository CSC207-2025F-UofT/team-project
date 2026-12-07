package uses.addOutfit;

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
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddOutfitInteractorTest {

  private final RecordingOutput output = new RecordingOutput();

  @Test
  void addsNewOutfitToUser() {
    User user = new UserFactory().register("alice", "abc");

    new AddOutfitInteractor(loggedIn(user), output).execute(new AddOutfitInputData("Summer"));

    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
  }

  @Test
  void newOutfitStartsEmpty() {
    User user = new UserFactory().register("alice", "abc");

    new AddOutfitInteractor(loggedIn(user), output).execute(new AddOutfitInputData("Summer"));

    assertTrue(user.getOutfitItemIds("Summer").isEmpty());
  }

  @Test
  void successCallsSuccessViewOnly() {
    User user = new UserFactory().register("alice", "abc");

    new AddOutfitInteractor(loggedIn(user), output).execute(new AddOutfitInputData("Summer"));

    assertEquals(1, output.successCalls);
    assertEquals(0, output.failCalls);
    assertNull(output.failMessage);
  }

  @Test
  void duplicateOutfitCallsFailViewWithMessage() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new AddOutfitInteractor(loggedIn(user), output).execute(new AddOutfitInputData("Summer"));

    assertEquals(1, output.failCalls);
    assertEquals("Collection already exists: Summer", output.failMessage);
    assertEquals(0, output.successCalls);
  }

  @Test
  void duplicateOutfitDoesNotChangeUser() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));

    new AddOutfitInteractor(loggedIn(user), output).execute(new AddOutfitInputData("Summer"));

    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
    assertEquals(Set.of("p1"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void addingSavedOutfitFailsAndKeepsSavedProducts() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p1"));

    new AddOutfitInteractor(loggedIn(user), output).execute(new AddOutfitInputData("Saved"));

    assertEquals("Collection already exists: Saved", output.failMessage);
    assertEquals(0, output.successCalls);
    assertEquals(Set.of("p1"), user.getSavedItemIDs());
  }

  @Test
  void outfitNameIsCaseSensitive() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new AddOutfitInteractor(loggedIn(user), output).execute(new AddOutfitInputData("summer"));

    assertEquals(1, output.successCalls);
    assertEquals(Set.of("Saved", "Summer", "summer"), user.getOutfitNames());
  }

  @Test
  void canAddSeveralDifferentOutfitsInARow() {
    User user = new UserFactory().register("alice", "abc");
    AddOutfitInteractor interactor = new AddOutfitInteractor(loggedIn(user), output);

    interactor.execute(new AddOutfitInputData("Summer"));
    interactor.execute(new AddOutfitInputData("Winter"));
    interactor.execute(new AddOutfitInputData("Work"));

    assertEquals(Set.of("Saved", "Summer", "Winter", "Work"), user.getOutfitNames());
    assertEquals(3, output.successCalls);
    assertEquals(0, output.failCalls);
  }

  @Test
  void addingSameOutfitTwiceSucceedsThenFails() {
    User user = new UserFactory().register("alice", "abc");
    AddOutfitInteractor interactor = new AddOutfitInteractor(loggedIn(user), output);

    interactor.execute(new AddOutfitInputData("Summer"));
    interactor.execute(new AddOutfitInputData("Summer"));

    assertEquals(1, output.successCalls);
    assertEquals(1, output.failCalls);
    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
  }

  @Test
  void canReAddOutfitAfterItWasRemoved() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));
    user.removeOutfit("Summer");

    new AddOutfitInteractor(loggedIn(user), output).execute(new AddOutfitInputData("Summer"));

    assertEquals(1, output.successCalls);
    assertTrue(user.getOutfitItemIds("Summer").isEmpty());
  }

  @Test
  void worksForUserReconstitutedFromStoredData() {
    User user = new UserFactory().reconstitute("bob", "pw",
            Map.of("Party", products("a"), "Saved", products("c")));
    AddOutfitInteractor interactor = new AddOutfitInteractor(loggedIn(user), output);

    interactor.execute(new AddOutfitInputData("Party"));
    assertEquals("Collection already exists: Party", output.failMessage);

    interactor.execute(new AddOutfitInputData("Beach"));
    assertEquals(Set.of("Party", "Saved", "Beach"), user.getOutfitNames());
    assertEquals(Set.of("a"), user.getOutfitItemIds("Party"));
  }

  @Test
  void failMessageIsReplacedByLaterFailure() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    AddOutfitInteractor interactor = new AddOutfitInteractor(loggedIn(user), output);

    interactor.execute(new AddOutfitInputData("Summer"));
    interactor.execute(new AddOutfitInputData("Winter"));

    assertEquals(2, output.failCalls);
    assertEquals("Collection already exists: Winter", output.failMessage);
  }

  @Test
  void inputDataExposesOutfitName() {
    assertEquals("Summer", new AddOutfitInputData("Summer").getOutfitName());
  }
  private static final class RecordingOutput implements AddOutfitOutputBoundary {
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
