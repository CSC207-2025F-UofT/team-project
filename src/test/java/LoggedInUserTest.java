//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.Set;
//
//import entity.User;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//class UserTest {
//
//  private HashMap<String, HashSet<String>> outfits;
//  private User user;
//  private static final String USERNAME = "alice";
//  private static final String SAVED = "Saved";
//  private static final String OUTFITNAME = "Summer";
//
//  @BeforeEach
//  void setUp() {
//    outfits = new HashMap<>();
//    outfits.put(SAVED, new HashSet<>(Set.of("p1", "p2")));
//    outfits.put(OUTFITNAME, new HashSet<>(Set.of("p3")));
//    user = new User(USERNAME, outfits);
//  }
//
//  // ---------- basics ----------
//
//  @Test
//  void getUsername_returnsUsername() {
//    assertEquals("alice", user.getUsername());
//  }
//
//
//  // ---------- constructor ----------
//
//  @Test
//  void constructor_copiesMap_laterChangesToOriginalMapDoNotAffectUser() {
//    outfits.put("Winter", new HashSet<>());
//    assertThrows(IllegalArgumentException.class,
//            () -> user.addProductToOutfit("Winter", "p9"));
//  }
//
//  @Test
//  void constructor_copiesSets_laterChangesToOriginalSetsDoNotAffectUser() {
//    outfits.get("Saved").add("p99");
//    assertFalse(user.productIsSaved("p99"));
//  }
//
//  @Test
//  void constructor_addsSavedOutfitWhenMissing() {
//    User newUser = new User("bob", new HashMap<>());
//    newUser.saveProduct("p1");   // would throw if "Saved" did not exist
//    assertTrue(newUser.productIsSaved("p1"));
//  }
//
//  // ---------- queries ----------
//
//  @Test
//  void productIsSaved_trueForSavedProduct() {
//    assertTrue(user.productIsSaved("p1"));
//  }
//
//  @Test
//  void productIsSaved_falseForUnsavedProduct() {
//    assertFalse(user.productIsSaved("p3"));
//  }
//
//  @Test
//  void outfitContainsProduct_trueWhenPresent() {
//    assertTrue(user.outfitContainsProduct("Summer", "p3"));
//  }
//
//  @Test
//  void outfitContainsProduct_falseWhenProductAbsent() {
//    assertFalse(user.outfitContainsProduct("Summer", "p1"));
//  }
//
//  @Test
//  void outfitContainsProduct_missingOutfit_throws() {
//    assertThrows(IllegalArgumentException.class,
//            () -> user.outfitContainsProduct("Nope", "p1"));
//  }
//
//
//  @Test
//  void getSavedItemIDs_returnsSavedItems() {
//    assertEquals(Set.of("p1", "p2"), user.getSavedItemIDs());
//  }
//
//  @Test
//  void getSavedItemIDs_returnsCopy_modifyingItDoesNotAffectUser() {
//    HashSet<String> copy = user.getSavedItemIDs();
//    copy.add("hacked");
//    copy.remove("p1");
//    assertTrue(user.productIsSaved("p1"));
//    assertFalse(user.productIsSaved("hacked"));
//  }
//
//  @Test
//  void getOutfitItemIds_returnsItemsOfOutfit() {
//    assertEquals(Set.of("p3"), user.getOutfitItemIds("Summer"));
//  }
//
//  @Test
//  void getOutfitItemIds_returnsCopy() {
//    user.getOutfitItemIds("Summer").add("hacked");
//    assertFalse(user.outfitContainsProduct("Summer", "hacked"));
//  }
//
//  @Test
//  void getOutfitItemIds_missingOutfit_throws() {
//    assertThrows(IllegalArgumentException.class,
//            () -> user.getOutfitItemIds("Nope"));
//  }
//
//  // ---------- addProductToOutfit ----------
//
//  @Test
//  void addProductToOutfit_addsProduct() {
//    user.addProductToOutfit("Summer", "p10");
//    assertTrue(user.outfitContainsProduct("Summer", "p10"));
//  }
//
//  @Test
//  void addProductToOutfit_alreadyPresent_doesNotThrowOrDuplicate() {
//    user.addProductToOutfit("Summer", "p3");
//    assertEquals(1, user.getOutfitItemIds("Summer").size());
//  }
//
//  @Test
//  void addProductToOutfit_missingOutfit_throws() {
//    assertThrows(IllegalArgumentException.class,
//            () -> user.addProductToOutfit("Nope", "p1"));
//  }
//
//  @Test
//  void addProductToOutfit_missingOutfit_doesNotCreateIt() {
//    assertThrows(IllegalArgumentException.class,
//            () -> user.addProductToOutfit("Nope", "p1"));
//    assertFalse(user.getOutfitNames().contains("Nope"));
//  }
//
//  // ---------- removeProductFromOutfit ----------
//
//  @Test
//  void removeProductFromOutfit_removesProduct() {
//    user.removeProductFromOutfit("Summer", "p3");
//    assertFalse(user.outfitContainsProduct("Summer", "p3"));
//  }
//
//  @Test
//  void removeProductFromOutfit_productAbsent_doesNotThrow() {
//    user.removeProductFromOutfit("Summer", "not-there");
//    assertEquals(Set.of("p3"), user.getOutfitItemIds("Summer"));
//  }
//
//  @Test
//  void removeProductFromOutfit_missingOutfit_throws() {
//    assertThrows(IllegalArgumentException.class,
//            () -> user.removeProductFromOutfit("Nope", "p1"));
//  }
//
//  @Test
//  void removeProductFromOutfit_lastItem_keepsEmptyOutfit() {
//    user.removeProductFromOutfit("Summer", "p3");
//    assertTrue(user.getOutfitItemIds("Summer").isEmpty());
//    user.addProductToOutfit("Summer", "p4");   // outfit still exists
//    assertTrue(user.outfitContainsProduct("Summer", "p4"));
//  }
//
//  // ---------- saveProduct / unsaveProduct ----------
//
//  @Test
//  void saveProduct_addsToSaved() {
//    user.saveProduct("p50");
//    assertTrue(user.productIsSaved("p50"));
//  }
//
//  @Test
//  void saveProduct_twice_doesNotThrow() {
//    user.saveProduct("p50");
//    user.saveProduct("p50");
//    assertTrue(user.productIsSaved("p50"));
//  }
//
//  @Test
//  void unsaveProduct_removesFromSaved() {
//    user.unsaveProduct("p1");
//    assertFalse(user.productIsSaved("p1"));
//  }
//
//  @Test
//  void unsaveProduct_notSaved_doesNotThrow() {
//    user.unsaveProduct("not-there");
//    assertEquals(2, user.getSavedItemIDs().size());
//  }
//
//  // ---------- addOutfit ----------
//
//  @Test
//  void addOutfit_createsEmptyOutfit() {
//    user.addOutfit("Winter");
//    assertTrue(user.getOutfitItemIds("Winter").isEmpty());
//    user.addProductToOutfit("Winter", "p1");   // usable after creation
//    assertTrue(user.outfitContainsProduct("Winter", "p1"));
//  }
//
//  @Test
//  void addOutfit_existingOutfit_throws() {
//    assertThrows(IllegalArgumentException.class, () -> user.addOutfit("Summer"));
//  }
//
//  @Test
//  void addOutfit_existingOutfit_doesNotWipeItems() {
//    assertThrows(IllegalArgumentException.class, () -> user.addOutfit("Summer"));
//    assertTrue(user.outfitContainsProduct("Summer", "p3"));
//  }
//
//  @Test
//  void addOutfit_saved_throws() {
//    assertThrows(IllegalArgumentException.class, () -> user.addOutfit("Saved"));
//    assertTrue(user.productIsSaved("p1"));
//  }
//
//  // ---------- removeOutfit ----------
//
//  @Test
//  void removeOutfit_removesOutfit() {
//    user.removeOutfit("Summer");
//    assertThrows(IllegalArgumentException.class,
//            () -> user.outfitContainsProduct("Summer", "p3"));
//    assertThrows(IllegalArgumentException.class,
//            () -> user.addProductToOutfit("Summer", "p1"));
//  }
//
//  @Test
//  void removeOutfit_missingOutfit_throws() {
//    assertThrows(IllegalArgumentException.class, () -> user.removeOutfit("Nope"));
//  }
//
//  @Test
//  void removeOutfit_saved_throwsAndKeepsSaved() {
//    assertThrows(IllegalArgumentException.class, () -> user.removeOutfit(SAVED));
//    assertTrue(user.productIsSaved("p1"));
//  }
//
//  // ---------- getOutfitNames ----------
//
//  @Test
//  void getOutfitNames_returnsAllOutfitNames() {
//    assertEquals(Set.of("Saved", "Summer"), user.getOutfitNames());
//  }
//
//  @Test
//  void getOutfitNames_returnsCopy() {
//    user.getOutfitNames().add("hacked");
//    assertFalse(user.getOutfitNames().contains("hacked"));
//  }
//
//  @Test
//  void getOutfitNames_reflectsAddAndRemove() {
//    user.addOutfit("Winter");
//    user.removeOutfit("Summer");
//    assertEquals(Set.of("Saved", "Winter"), user.getOutfitNames());
//  }
//
//}