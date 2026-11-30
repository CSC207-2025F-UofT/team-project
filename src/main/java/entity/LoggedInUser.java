package entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class LoggedInUser implements User {

  private static final String SAVED = "Saved";

  private final String username;
  private final HashMap<String, HashSet<String>> outfitList;

  /**
   * Creates a LoggedInUser with username as provided and a copy of outfitList, add a "Saved"
   * outfit if not existed
   * @param username
   * @param outfitList
   */
  public LoggedInUser(String username, HashMap<String, HashSet<String>> outfitList) {
    this.username = username;
    this.outfitList = new HashMap<>();
    for (Map.Entry<String, HashSet<String>> entry : outfitList.entrySet()) {
      this.outfitList.put(entry.getKey(), new HashSet<>(entry.getValue()));
    }
    this.outfitList.putIfAbsent(SAVED, new HashSet<>());
  }

  /**
   * Returns this LoggedInUser's username
   */
  @Override
  public String getUsername() {
    return this.username;
  }

  /**
   * Returns true because this user is logged in
   */
  @Override
  public boolean isLoggedIn() {
    return true;
  }

  /**
   * Returns whether the product is saved
   * @param productID
   */
  public boolean productIsSaved(String productID) {
    return outfitContainsProduct(SAVED, productID);
  }

  /**
   * Returns whether the product is in the outfit, throws an exception if there is no
   * such outfit
   * @param outfitName
   * @param productID
   */
  public boolean outfitContainsProduct(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    return outfit.contains(productID);
  }

  /**
   * Returns a HashSet of saved products' IDs
   * @return
   */
  public HashSet<String> getSavedItemIDs() {
    return getOutfitItemIds(SAVED);
  }

  /**
   * Returns a HashSet of productIDs of products in the outfit, throws an exception if no such
   * outfit exists
   * @param outfitName
   */
  public HashSet<String> getOutfitItemIds(String outfitName) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    return new HashSet<>(outfit);
  }

  /**
   * Adds a product to an outfit, throws an exception if the outfit doesn't exist
   * @param outfitName
   * @param productID
   */
  public void addProductToOutfit(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    outfit.add(productID);   // already present is fine, no exception
  }

  /**
   * Removes a product from an outfit, throws an exception if the outfit doesn't exist
   * @param outfitName
   * @param productID
   */
  public void removeProductFromOutfit(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    outfit.remove(productID);   // not present is fine
  }

  /**
   * Saves a product
   * @param productID
   */
  public void saveProduct(String productID){
    addProductToOutfit(SAVED, productID);
  }

  /**
   * Unsaves a product
   * @param productID
   */
  public void unsaveProduct(String productID){
    removeProductFromOutfit(SAVED, productID);
  }

  /**
   * Adds an outfit, throws an exception if the outfit already exists
   * @param outfitName
   */
  public void addOutfit(String outfitName) {
    if (outfitList.containsKey(outfitName)) {
      throw new IllegalArgumentException("Outfit already exists: " + outfitName);
    }
    outfitList.put(outfitName, new HashSet<>());
  }

  /**
   * Removes an outfit, throws an exception if it is Saved outfit or no such outfit exists
   * @param outfitName
   */
  public void removeOutfit(String outfitName) {
    if (SAVED.equals(outfitName)) {
      throw new IllegalArgumentException("The Saved outfit cannot be removed");
    }
    if (outfitList.remove(outfitName) == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
  }

  /**
   * Returns a HashSet of outfits' names
   */
  public HashSet<String> getOutfitNames() {
    return new HashSet<>(outfitList.keySet());
  }
}
