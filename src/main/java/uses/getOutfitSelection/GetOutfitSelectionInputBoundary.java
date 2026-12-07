package uses.getOutfitSelection;

/**
 * Input boundary of the get-outfit-selection use case, which lists the user's collections and which
 * of them hold a given product. Controllers call it to run the use case.
 */
public interface GetOutfitSelectionInputBoundary {
  void execute(GetOutfitSelectionInputData input);
}
