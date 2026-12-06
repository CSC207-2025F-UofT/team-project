package uses.getOutfitProducts;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetOutfitProductsInteractorTest {

  private final RecordingOutput output = new RecordingOutput();

  @Test
  void newUserSavedOutfitIsEmpty() {
    User user = new UserFactory().register("alice", "abc");

    new GetOutfitProductsInteractor(user, output).execute(new GetOutfitProductsInputData("Saved"));

    assertNotNull(output.data);
    assertTrue(output.data.getProductIDs().isEmpty());
  }

  @Test
  void returnsProductsOfSavedOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct("p1");
    user.saveProduct("p2");

    new GetOutfitProductsInteractor(user, output).execute(new GetOutfitProductsInputData("Saved"));

    assertEquals(Set.of("p1", "p2"), output.data.getProductIDs());
  }

  @Test
  void returnsProductsOfCustomOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "p1");
    user.addProductToOutfit("Summer", "p3");

    new GetOutfitProductsInteractor(user, output).execute(new GetOutfitProductsInputData("Summer"));

    assertEquals(Set.of("p1", "p3"), output.data.getProductIDs());
  }

  @Test
  void emptyCustomOutfitReturnsEmptySet() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Work");

    new GetOutfitProductsInteractor(user, output).execute(new GetOutfitProductsInputData("Work"));

    assertTrue(output.data.getProductIDs().isEmpty());
  }

  @Test
  void onlyReturnsProductsFromRequestedOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    user.addProductToOutfit("Summer", "p1");
    user.addProductToOutfit("Winter", "p2");
    user.saveProduct("p3");

    GetOutfitProductsInteractor interactor = new GetOutfitProductsInteractor(user, output);

    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertEquals(Set.of("p1"), output.data.getProductIDs());

    interactor.execute(new GetOutfitProductsInputData("Winter"));
    assertEquals(Set.of("p2"), output.data.getProductIDs());

    interactor.execute(new GetOutfitProductsInputData("Saved"));
    assertEquals(Set.of("p3"), output.data.getProductIDs());
  }

  @Test
  void sameProductInMultipleOutfitsIsReturnedForEach() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.saveProduct("p1");
    user.addProductToOutfit("Summer", "p1");

    GetOutfitProductsInteractor interactor = new GetOutfitProductsInteractor(user, output);

    interactor.execute(new GetOutfitProductsInputData("Saved"));
    assertEquals(Set.of("p1"), output.data.getProductIDs());

    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertEquals(Set.of("p1"), output.data.getProductIDs());
  }

  @Test
  void duplicateAddsAppearOnlyOnce() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "p1");
    user.addProductToOutfit("Summer", "p1");

    new GetOutfitProductsInteractor(user, output).execute(new GetOutfitProductsInputData("Summer"));

    assertEquals(1, output.data.getProductIDs().size());
  }

  @Test
  void worksForUserReconstitutedFromStoredData() {
    User user = new UserFactory().reconstitute("bob", "pw",
            Map.of("Party", Set.of("a", "b"), "Saved", Set.of("c")));

    new GetOutfitProductsInteractor(user, output).execute(new GetOutfitProductsInputData("Party"));

    assertEquals(Set.of("a", "b"), output.data.getProductIDs());
  }

  @Test
  void reflectsChangesMadeBetweenCalls() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    GetOutfitProductsInteractor interactor = new GetOutfitProductsInteractor(user, output);

    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertTrue(output.data.getProductIDs().isEmpty());

    user.addProductToOutfit("Summer", "p1");
    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertEquals(Set.of("p1"), output.data.getProductIDs());

    user.removeProductFromOutfit("Summer", "p1");
    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertTrue(output.data.getProductIDs().isEmpty());
  }

  @Test
  void presenterIsCalledExactlyOncePerExecute() {
    User user = new UserFactory().register("alice", "abc");

    new GetOutfitProductsInteractor(user, output).execute(new GetOutfitProductsInputData("Saved"));

    assertEquals(1, output.calls);
  }

  @Test
  void mutatingReturnedSetDoesNotChangeUser() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", "p1");

    new GetOutfitProductsInteractor(user, output).execute(new GetOutfitProductsInputData("Summer"));
    output.data.getProductIDs().add("hacked");
    output.data.getProductIDs().remove("p1");

    assertEquals(Set.of("p1"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void returnedSetIsNotTheUsersInternalSet() {
    User user = new UserFactory().register("alice", "abc");
    GetOutfitProductsInteractor interactor = new GetOutfitProductsInteractor(user, output);

    interactor.execute(new GetOutfitProductsInputData("Saved"));
    Set<String> first = output.data.getProductIDs();
    interactor.execute(new GetOutfitProductsInputData("Saved"));

    assertNotSame(first, output.data.getProductIDs());
  }

  @Test
  void inputDataExposesOutfitName() {
    assertEquals("Summer", new GetOutfitProductsInputData("Summer").getOutfitName());
  }

  @Test
  void outputDataExposesProductIds() {
    Set<String> ids = Set.of("p1", "p2");
    assertEquals(ids, new GetOutfitProductsOutputData(ids, "summer").getProductIDs());
  }

  private static final class RecordingOutput implements GetOutfitProductsOutputBoundary {
    GetOutfitProductsOutputData data;
    int calls;

    @Override
    public void prepareSuccessView(GetOutfitProductsOutputData output) {
      this.data = output;
      this.calls++;
    }
  }
}