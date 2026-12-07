package uses.toggleSaveProduct;

import entity.Product;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;

import static uses.session.TestSessions.loggedIn;
import static entity.TestProducts.product;
import static entity.TestProducts.products;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToggleSaveProductInteractorTest {

  private final RecordingOutput output = new RecordingOutput();
  private final FakeCatalog catalog = new FakeCatalog();

  private static ToggleSaveProductInputData input(User user, String productID) {
    return new ToggleSaveProductInputData(productID);
  }

  @Test
  void unsavedProductBecomesSaved() {
    User user = new UserFactory().register("alice", "abc");

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertTrue(user.productIsSaved("p1"));
  }

  @Test
  void savedProductBecomesUnsaved() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p1"));

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertFalse(user.productIsSaved("p1"));
  }

  @Test
  void togglingTwiceRestoresOriginalState() {
    User user = new UserFactory().register("alice", "abc");
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(loggedIn(user), catalog, output);

    interactor.execute(input(user, "p1"));
    assertTrue(user.productIsSaved("p1"));

    interactor.execute(input(user, "p1"));
    assertFalse(user.productIsSaved("p1"));
  }

  @Test
  void togglingThreeTimesLeavesProductSaved() {
    User user = new UserFactory().register("alice", "abc");
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(loggedIn(user), catalog, output);

    interactor.execute(input(user, "p1"));
    interactor.execute(input(user, "p1"));
    interactor.execute(input(user, "p1"));

    assertTrue(user.productIsSaved("p1"));
  }

  @Test
  void onlyTheToggledProductChanges() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p2"));

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertEquals(Set.of("p1", "p2"), user.getSavedItemIDs());
  }

  @Test
  void unsavingLeavesOtherSavedProductsInPlace() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p1"));
    user.saveProduct(product("p2"));

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertEquals(Set.of("p2"), user.getSavedItemIDs());
  }

  @Test
  void togglingDifferentProductsIsIndependent() {
    User user = new UserFactory().register("alice", "abc");
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(loggedIn(user), catalog, output);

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
    user.addProductToOutfit("Summer", product("p1"));

    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(loggedIn(user), catalog, output);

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
    user.saveProduct(product("p1"));
    user.addProductToOutfit("Summer", product("p1"));

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertFalse(user.productIsSaved("p1"));
    assertEquals(Set.of("p1"), user.getOutfitItemIds("Summer"));
  }

  @Test
  void worksForUserReconstitutedFromStoredData() {
    User user = new UserFactory().reconstitute("bob", "pw",
            Map.of("Saved", products("a", "b"), "Party", products("a")));
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(loggedIn(user), catalog, output);

    interactor.execute(input(user, "a"));
    interactor.execute(input(user, "c"));

    assertEquals(Set.of("b", "c"), user.getSavedItemIDs());
    assertEquals(Set.of("a"), user.getOutfitItemIds("Party"));
  }

  @Test
  void presenterIsCalledOncePerExecuteWhenSaving() {
    User user = new UserFactory().register("alice", "abc");

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertEquals(1, output.calls);
  }

  @Test
  void presenterIsCalledOncePerExecuteWhenUnsaving() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p1"));

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertEquals(1, output.calls);
  }

  @Test
  void presenterCallCountGrowsWithEachToggle() {
    User user = new UserFactory().register("alice", "abc");
    ToggleSaveProductInteractor interactor = new ToggleSaveProductInteractor(loggedIn(user), catalog, output);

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

  @Test
  void savingStoresTheCatalogProduct() {
    User user = new UserFactory().register("alice", "abc");

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertEquals(1, user.getSavedProducts().size());
    assertEquals("p1", user.getSavedProducts().get(0).getId());
  }

  @Test
  void unsavingDoesNotLookUpTheProduct() {
    User user = new UserFactory().register("alice", "abc");
    user.saveProduct(product("p1"));

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertEquals(0, catalog.lookups);
  }

  @Test
  void missingProductPreparesFailViewAndSavesNothing() {
    User user = new UserFactory().register("alice", "abc");
    catalog.missing.add("gone");

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "gone"));

    assertFalse(user.productIsSaved("gone"));
    assertEquals(ToggleSaveProductInteractor.PRODUCT_NOT_FOUND, output.failMessage);
    assertEquals(0, output.calls);
  }

  @Test
  void dataAccessFailurePreparesFriendlyFailureView() {
    User user = new UserFactory().register("alice", "abc");
    catalog.fail = true;

    new ToggleSaveProductInteractor(loggedIn(user), catalog, output).execute(input(user, "p1"));

    assertFalse(user.productIsSaved("p1"));
    assertEquals(ToggleSaveProductInteractor.LOOKUP_FAILED, output.failMessage);
    assertEquals(0, output.calls);
  }

  private static final class RecordingOutput implements ToggleSaveProductOutputBoundary {
    int calls;
    String failMessage;

    @Override
    public void prepareSuccessView() {
      this.calls++;
    }

    @Override
    public void prepareFailView(String failMessage) {
      this.failMessage = failMessage;
    }
  }

  private static final class FakeCatalog implements ToggleSaveProductDataAccessInterface {
    final Set<String> missing = new HashSet<>();
    boolean fail;
    int lookups;

    @Override
    public Optional<Product> findProductById(String productID) {
      lookups++;
      if (fail) {
        throw new RuntimeException("connection refused");
      }
      return missing.contains(productID) ? Optional.empty() : Optional.of(product(productID));
    }
  }
}