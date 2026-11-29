package entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class LoggedInUser implements User {

  private static final String SAVED = "Saved";

  private final String username;
  private final HashMap<String, HashSet<String>> outfitList;

  public LoggedInUser(String username, HashMap<String, HashSet<String>> outfitList) {
    this.username = username;
    this.outfitList = new HashMap<>();
    for (Map.Entry<String, HashSet<String>> entry : outfitList.entrySet()) {
      this.outfitList.put(entry.getKey(), new HashSet<>(entry.getValue()));
    }
    this.outfitList.putIfAbsent(SAVED, new HashSet<>());
  }

  @Override
  public String getUsername() {
    return this.username;
  }

  @Override
  public boolean isLoggedIn() {
    return true;
  }

  public boolean productIsSaved(String productID) {
    return outfitContainsProduct(SAVED, productID);
  }

  public boolean outfitContainsProduct(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    return outfit != null && outfit.contains(productID);
  }

  public HashSet<String> getSavedItemIDs() {
    return getOutfitItemIds(SAVED);
  }

  public HashSet<String> getOutfitItemIds(String outfitName) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    return new HashSet<>(outfit);
  }

  public void addProductToOutfit(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    outfit.add(productID);   // already present is fine, no exception
  }

  public void removeProductFromOutfit(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    outfit.remove(productID);   // not present is fine
  }

  public void saveProduct(String productID){
    addProductToOutfit(SAVED, productID);
  }

  public void unsaveProduct(String productID){
    removeProductFromOutfit(SAVED, productID);
  }

  public void addOutfit(String outfitName) {
    if (outfitList.containsKey(outfitName)) {
      throw new IllegalArgumentException("Outfit already exists: " + outfitName);
    }
    outfitList.put(outfitName, new HashSet<>());
  }

  public void removeOutfit(String outfitName) {
    if (SAVED.equals(outfitName)) {
      throw new IllegalArgumentException("The Saved outfit cannot be removed");
    }
    if (outfitList.remove(outfitName) == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
  }

  public HashSet<String> getOutfitNames() {
    return new HashSet<>(outfitList.keySet());
  }
}
