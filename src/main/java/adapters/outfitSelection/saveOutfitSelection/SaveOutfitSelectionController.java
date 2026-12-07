package adapters.outfitSelection.saveOutfitSelection;

import uses.saveOutfitSelection.SaveOutfitSelectionInputBoundary;
import uses.saveOutfitSelection.SaveOutfitSelectionInputData;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Saves which outfits a product is in. Saving may look the product up in the database, so it
 * runs off the Swing thread, one save at a time; the result arrives through the view model.
 */
public class SaveOutfitSelectionController {
  private final SaveOutfitSelectionInputBoundary interactor;
  private final ExecutorService executor;

  public SaveOutfitSelectionController(SaveOutfitSelectionInputBoundary interactor) {
    this.interactor = interactor;
    this.executor = Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, "save-outfit-selection-controller");
      thread.setDaemon(true);
      return thread;
    });
  }

  public void execute(Map<String, Boolean> outfitSelection, String productID) {
    // Copied now, so later edits in the view cannot change what is saved.
    SaveOutfitSelectionInputData input =
            new SaveOutfitSelectionInputData(new LinkedHashMap<>(outfitSelection), productID);
    executor.execute(() -> interactor.execute(input));
  }
}
