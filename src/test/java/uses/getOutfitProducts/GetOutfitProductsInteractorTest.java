package uses.getOutfitProducts;

import entity.Product;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;
import uses.browse.ProductSummary;

import java.util.Map;
import java.util.List;
import java.util.Set;

import static uses.session.TestSessions.loggedIn;
import static entity.TestProducts.product;
import static entity.TestProducts.products;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetOutfitProductsInteractorTest {

  private final RecordingOutput output = new RecordingOutput();

  @Test
  void newUserSavedOutfitIsEmpty() {
    User user = new UserFactory().register("alice", "abc");

    new GetOutfitProductsInteractor(loggedIn(user), output).execute(new GetOutfitProductsInputData("Saved"));

    assertNotNull(output.data);
    assertTrue(output.data.getProductIDs().isEmpty());
  }

  @Test
  void returnsProductsOfSavedOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p1"));
    user.saveProduct(product("p2"));

    new GetOutfitProductsInteractor(loggedIn(user), output).execute(new GetOutfitProductsInputData("Saved"));

    assertEquals(Set.of("p1", "p2"), output.data.getProductIDs());
  }

  @Test
  void returnsProductsOfCustomOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));
    user.addProductToOutfit("Summer", product("p3"));

    new GetOutfitProductsInteractor(loggedIn(user), output).execute(new GetOutfitProductsInputData("Summer"));

    assertEquals(Set.of("p1", "p3"), output.data.getProductIDs());
  }

  @Test
  void emptyCustomOutfitReturnsEmptySet() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Work");

    new GetOutfitProductsInteractor(loggedIn(user), output).execute(new GetOutfitProductsInputData("Work"));

    assertTrue(output.data.getProductIDs().isEmpty());
  }

  @Test
  void onlyReturnsProductsFromRequestedOutfit() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addOutfit("Winter");
    user.addProductToOutfit("Summer", product("p1"));
    user.addProductToOutfit("Winter", product("p2"));
    user.saveProduct(product("p3"));

    GetOutfitProductsInteractor interactor = new GetOutfitProductsInteractor(loggedIn(user), output);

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
    user.saveProduct(product("p1"));
    user.addProductToOutfit("Summer", product("p1"));

    GetOutfitProductsInteractor interactor = new GetOutfitProductsInteractor(loggedIn(user), output);

    interactor.execute(new GetOutfitProductsInputData("Saved"));
    assertEquals(Set.of("p1"), output.data.getProductIDs());

    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertEquals(Set.of("p1"), output.data.getProductIDs());
  }

  @Test
  void duplicateAddsAppearOnlyOnce() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));
    user.addProductToOutfit("Summer", product("p1"));

    new GetOutfitProductsInteractor(loggedIn(user), output).execute(new GetOutfitProductsInputData("Summer"));

    assertEquals(1, output.data.getProductIDs().size());
  }

  @Test
  void worksForUserReconstitutedFromStoredData() {
    User user = new UserFactory().reconstitute("bob", "pw",
            Map.of("Party", products("a", "b"), "Saved", products("c")));

    new GetOutfitProductsInteractor(loggedIn(user), output).execute(new GetOutfitProductsInputData("Party"));

    assertEquals(Set.of("a", "b"), output.data.getProductIDs());
  }

  @Test
  void reflectsChangesMadeBetweenCalls() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    GetOutfitProductsInteractor interactor = new GetOutfitProductsInteractor(loggedIn(user), output);

    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertTrue(output.data.getProductIDs().isEmpty());

    user.addProductToOutfit("Summer", product("p1"));
    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertEquals(Set.of("p1"), output.data.getProductIDs());

    user.removeProductFromOutfit("Summer", "p1");
    interactor.execute(new GetOutfitProductsInputData("Summer"));
    assertTrue(output.data.getProductIDs().isEmpty());
  }

  @Test
  void presenterIsCalledExactlyOncePerExecute() {
    User user = new UserFactory().register("alice", "abc");

    new GetOutfitProductsInteractor(loggedIn(user), output).execute(new GetOutfitProductsInputData("Saved"));

    assertEquals(1, output.calls);
  }

  @Test
  void mutatingReturnedSetDoesNotChangeUser() {
    User user = new UserFactory().register("alice", "abc");
    user.addOutfit("Summer");
    user.addProductToOutfit("Summer", product("p1"));

    new GetOutfitProductsInteractor(loggedIn(user), output).execute(new GetOutfitProductsInputData("Summer"));
    output.data.getProductIDs().add("hacked");
    output.data.getProductIDs().remove("p1");

    assertEquals(Set.of("p1"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void returnedSetIsNotTheUsersInternalSet() {
    User user = new UserFactory().register("alice", "abc");
    GetOutfitProductsInteractor interactor = new GetOutfitProductsInteractor(loggedIn(user), output);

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
    List<ProductSummary> products = List.of(
            new ProductSummary("p1", "Shirt", ""), new ProductSummary("p2", "Shorts", ""));
    assertEquals(Set.of("p1", "p2"),
            new GetOutfitProductsOutputData(products, "summer").getProductIDs());
  }

  @Test
  void productsComeBackInTheOrderTheyWereAddedWithDetails() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(Product.builder().id("p2").title("Red scarf").build());
    user.saveProduct(Product.builder().id("p1").title("Blue hat").build());

    new GetOutfitProductsInteractor(loggedIn(user), output)
            .execute(new GetOutfitProductsInputData("Saved"));

    assertEquals(2, output.data.getProducts().size());
    assertEquals("p2", output.data.getProducts().get(0).getId());
    assertEquals("Red scarf", output.data.getProducts().get(0).getTitle());
    assertEquals("Blue hat", output.data.getProducts().get(1).getTitle());
  }

  @Test
  void productWithMainImageShowsThatImageFirst() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(Product.builder().id("p1").title("Hat").images(List.of(
            Product.Image.builder().url("https://img/side.jpg").build(),
            Product.Image.builder().url("https://img/main.jpg").isMainImage(true).build()))
            .build());

    new GetOutfitProductsInteractor(loggedIn(user), output)
            .execute(new GetOutfitProductsInputData("Saved"));

    assertEquals("https://img/main.jpg", output.data.getProducts().get(0).getImageUrl());
  }

  @Test
  void outputProductListCannotBeChanged() {
    GetOutfitProductsOutputData data = new GetOutfitProductsOutputData(
            List.of(new ProductSummary("p1", "Shirt", "")), "Saved");

    assertThrows(UnsupportedOperationException.class, () -> data.getProducts().clear());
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
