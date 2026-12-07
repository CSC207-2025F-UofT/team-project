package uses.saveOutfitSelection;

/**
 * Input boundary of the save-outfit-selection use case, which puts a product into the ticked
 * collections and takes it out of the others. Controllers call it to run the use case.
 */
public interface SaveOutfitSelectionInputBoundary {
  void execute(SaveOutfitSelectionInputData input);
}
