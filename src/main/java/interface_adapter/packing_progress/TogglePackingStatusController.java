package interface_adapter.packing_progress;

import use_case.packing_progress.TogglePackingStatusInputBoundary;
import use_case.packing_progress.TogglePackingStatusInputData;

public class TogglePackingStatusController{

  private final TogglePackingStatusInputBoundary interactor;

  public TogglePackingStatusController(
      TogglePackingStatusInputBoundary interactor) {

    this.interactor = interactor;
  }

  public void execute(
      String userId,
      String itemId,
      boolean packed) {

    interactor.execute(
        new TogglePackingStatusInputData(
            userId,
            itemId,
            packed
        )
    );
  }
}
