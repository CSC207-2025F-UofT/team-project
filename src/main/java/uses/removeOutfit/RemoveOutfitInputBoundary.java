package uses.removeOutfit;

/**
 * Input boundary of the remove-outfit use case, which deletes one of the user's collections.
 * Controllers call it to run the use case.
 */
public interface RemoveOutfitInputBoundary {
  void execute(RemoveOutfitInputData input);
}
