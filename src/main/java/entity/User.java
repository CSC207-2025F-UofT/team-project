package entity;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A user and their outfits. Each outfit holds {@link Product}s keyed by product ID, so a
 * product counts as "in" an outfit by its ID even if its other details (price, stock) have
 * changed since it was added. The "Saved" outfit always exists and cannot be removed.
 */
public class User {

  public static final String SAVED = "Saved";

  @Getter
  private final String username;
  @Getter
  private final String password;
  private final Map<String, LinkedHashMap<String, Product>> outfitList;

  /**
   * Creates a user with the given username and a copy of the given outfits.
   * Add "Saved" outfit if the given outfits do not already include one.
   *
   * @param username the user's username
   * @param password the user's password, kept as a plain string for this course project
   * @param outfitList a map from outfit name to the products in that outfit
   * @throws IllegalArgumentException if any product or product ID is null
   */
  User(String username, String password,
       Map<String, ? extends Collection<Product>> outfitList) {
    this.username = username;
    this.password = password;
    this.outfitList = new HashMap<>();
    for (Map.Entry<String, ? extends Collection<Product>> entry : outfitList.entrySet()) {
      LinkedHashMap<String, Product> products = new LinkedHashMap<>();
      for (Product product : entry.getValue()) {
        products.put(requireId(product), product);
      }
      this.outfitList.put(entry.getKey(), products);
    }
    this.outfitList.putIfAbsent(SAVED, new LinkedHashMap<>());
  }

  /**
   * Checks whether a product is saved.
   *
   * @param productID the ID of the product to look for
   * @return true if the product is saved, false otherwise
   */
  public boolean productIsSaved(String productID) {
    return outfitContainsProduct(SAVED, productID);
  }

  /**
   * Checks the product is in the outfit.
   *
   * @param outfitName the name of the outfit to look into
   * @param productID the ID of the product to look for
   * @return true if the product is in the outfit, false otherwise
   * @throws IllegalArgumentException if no such outfit exists
   */
  public boolean outfitContainsProduct(String outfitName, String productID) {
    return outfit(outfitName).containsKey(productID);
  }

  /**
   * Returns the IDs of the saved products.
   *
   * @return a copy of the set of saved product IDs; changes to it do not affect this user
   */
  public HashSet<String> getSavedItemIDs() {
    return getOutfitItemIds(SAVED);
  }

  /**
   * Returns the IDs of products in the given outfit.
   *
   * @param outfitName the name of the outfit to look into
   * @return a copy of the set of this outfit's product IDs; changes to it do not affect this user
   * @throws IllegalArgumentException if no such outfit exists
   */
  public HashSet<String> getOutfitItemIds(String outfitName) {
    return new HashSet<>(outfit(outfitName).keySet());
  }

  /**
   * Returns the saved products, in the order they were saved.
   *
   * @return a copy of the list of saved products; changes to it do not affect this user
   */
  public List<Product> getSavedProducts() {
    return getOutfitProducts(SAVED);
  }

  /**
   * Returns the products in the given outfit, in the order they were added.
   *
   * @param outfitName the name of the outfit to look into
   * @return a copy of the list of this outfit's products; changes to it do not affect this user
   * @throws IllegalArgumentException if no such outfit exists
   */
  public List<Product> getOutfitProducts(String outfitName) {
    return new ArrayList<>(outfit(outfitName).values());
  }

  /**
   * Adds a product to an outfit. Adding a product whose ID is already in the outfit has no
   * effect.
   *
   * @param outfitName the name of the outfit to add into
   * @param product the product to add
   * @throws IllegalArgumentException if no such outfit exists, or the product or its ID is null
   */
  public void addProductToOutfit(String outfitName, Product product) {
    LinkedHashMap<String, Product> outfit = outfit(outfitName);
    outfit.putIfAbsent(requireId(product), product);
  }

  /**
   * Removes a product from an outfit. Removing a product that is not in the outfit has no effect.
   *
   * @param outfitName the name of the outfit to remove from
   * @param productID the ID of the product to remove
   * @throws IllegalArgumentException if no such outfit exists
   */
  public void removeProductFromOutfit(String outfitName, String productID) {
    outfit(outfitName).remove(productID);
  }

  /**
   * Saves a product.
   *
   * @param product the product being saved
   * @throws IllegalArgumentException if the product or its ID is null
   */
  public void saveProduct(Product product) {
    addProductToOutfit(SAVED, product);
  }

  /**
   * Unsaves a product.
   *
   * @param productID the ID of the product being unsaved
   */
  public void unsaveProduct(String productID) {
    removeProductFromOutfit(SAVED, productID);
  }

  /**
   * Adds a new, empty outfit.
   *
   * @param outfitName the name of the outfit being added
   * @throws IllegalArgumentException if outfit already exists or outfitName is blank or null
   */
  public void addOutfit(String outfitName) {
    if (outfitName == null || outfitName.isBlank()) {
      throw new IllegalArgumentException("Collection name cannot be empty");
    }
    if (outfitList.containsKey(outfitName)) {
      throw new IllegalArgumentException("Collection already exists: " + outfitName);
    }
    outfitList.put(outfitName, new LinkedHashMap<>());
  }

  /**
   * Removes an outfit and the products in it. The "Saved" outfit cannot be removed.
   *
   * @param outfitName the name of the outfit being removed
   * @throws IllegalArgumentException if it is Saved outfit or no such outfit exists
   */
  public void removeOutfit(String outfitName) {
    if (SAVED.equals(outfitName)) {
      throw new IllegalArgumentException("The Saved collection cannot be removed");
    }
    if (outfitList.remove(outfitName) == null) {
      throw new IllegalArgumentException("No such collection: " + outfitName);
    }
  }

  /**
   * Returns the names of this user's outfits.
   *
   * @return a copy of the set of outfit names; changes to it do not affect this user
   */
  public HashSet<String> getOutfitNames() {
    return new HashSet<>(outfitList.keySet());
  }

  private LinkedHashMap<String, Product> outfit(String outfitName) {
    LinkedHashMap<String, Product> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such collection: " + outfitName);
    }
    return outfit;
  }

  private static String requireId(Product product) {
    if (product == null || product.getId() == null) {
      throw new IllegalArgumentException("Product and its ID cannot be null");
    }
    return product.getId();
  }
}
