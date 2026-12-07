package uses.getOutfits;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static uses.session.TestSessions.loggedIn;
import static entity.TestProducts.product;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetOutfitsInteractorTest {

  private final RecordingOutput output = new RecordingOutput();

  @Test
  void newUserHasOnlySavedOutfit() {
    User user = new UserFactory().register("alice", "abc");

    new GetOutfitsInteractor(loggedIn(user), output).execute();

    assertNotNull(output.data);
    assertEquals(Set.of("Saved"), output.data.getOutfits());
  }

  @Test
  void returnsAllOutfitNamesIncludingCustomOnes() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Work");

    new GetOutfitsInteractor(loggedIn(user), output).execute();

    assertEquals(Set.of("Saved", "Summer", "Work"), output.data.getOutfits());
  }

  @Test
  void doesNotIncludeRemovedOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.removeOutfit("Summer");

    new GetOutfitsInteractor(loggedIn(user), output).execute();

    assertEquals(Set.of("Saved"), output.data.getOutfits());
  }

  @Test
  void reflectsOutfitsAddedBetweenCalls() {
    User user = new UserFactory().register("alice", "abc");
    GetOutfitsInteractor interactor = new GetOutfitsInteractor(loggedIn(user), output);

    interactor.execute();
    assertEquals(Set.of("Saved"), output.data.getOutfits());

    user.addOutfit("Winter");
    interactor.execute();

    assertEquals(Set.of("Saved", "Winter"), output.data.getOutfits());
  }

  @Test
  void presenterIsCalledExactlyOncePerExecute() {
    User user = new UserFactory().register("alice", "abc");

    new GetOutfitsInteractor(loggedIn(user), output).execute();

    assertEquals(1, output.calls);
  }

  @Test
  void mutatingReturnedSetDoesNotChangeUser() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");

    new GetOutfitsInteractor(loggedIn(user), output).execute();
    output.data.getOutfits().add("Hacked");

    assertTrue(user.getOutfitNames().contains("Summer"));
    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
  }

  @Test
  void outfitContentsDoNotAffectNames() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));
    user.saveProduct(product("p2"));

    new GetOutfitsInteractor(loggedIn(user), output).execute();

    assertEquals(Set.of("Saved", "Summer"), output.data.getOutfits());
  }

  @Test
  void successViewIsPreparedWithoutError() {
    new GetOutfitsInteractor(loggedIn(new UserFactory().register("alice", "abc")), output).execute();
    assertNull(output.error);
  }

  private static final class RecordingOutput implements GetOutfitsOutputBoundary {
    GetOutfitsOutputData data;
    String error;
    int calls;

    @Override
    public void prepareSuccessView(GetOutfitsOutputData output) {
      this.data = output;
      this.calls++;
    }
  }
}
