package uses.addOutfit;

/**
 * Input boundary of the add-outfit use case, which creates a new, empty collection for the user.
 * Controllers call it to run the use case.
 */
public interface AddOutfitInputBoundary {
  void execute(AddOutfitInputData input);
}
