package use_case.packing_progress;

import entity.PackingItem;
import entity.Trip;
import use_case.packing_checklist.PackingGateway;
import use_case.trip_management.TripGateway;

public class TogglePackingStatusInteractor
    implements TogglePackingStatusInputBoundary{
  private final PackingGateway packingGateway;
  private final TripGateway tripGateway;
  private final TogglePackingStatusOutputBoundary presenter;

  public TogglePackingStatusInteractor(
      PackingGateway packingGateway,
      TripGateway tripGateway,
      TogglePackingStatusOutputBoundary presenter) {

    this.packingGateway = packingGateway;
    this.tripGateway = tripGateway;
    this.presenter = presenter;
  }

  @Override
  public void execute(TogglePackingStatusInputData inputData) {
    if (inputData == null
        || inputData.getUserId() == null
        || inputData.getUserId().trim().isEmpty()
        || inputData.getItemId() == null
        || inputData.getItemId().trim().isEmpty()) {

      presenter.prepareFailView(
          "Invalid packing item or user information.");
      return;
    }

    PackingItem existingItem;
    Trip trip;

    try {
      existingItem = packingGateway.findById(
          inputData.getItemId());

      if (existingItem == null) {
        presenter.prepareFailView("Packing item not found.");
        return;
      }

      trip = tripGateway.findById(existingItem.getTripId());

    } catch (RuntimeException e) {
      presenter.prepareFailView("Unable to load packing item.");
      return;
    }

    if (trip == null) {
      presenter.prepareFailView("Trip not found.");
      return;
    }

    // Only the trip owner can update packing progress.
    if (!trip.getUserId().equals(inputData.getUserId())) {
      presenter.prepareFailView("You cannot modify another user's trip.");
      return;
    }

    // Create a new item while preserving its identity,
    // name, quantity and trip association.
    PackingItem updatedItem = new PackingItem(
        existingItem.getItemId(),
        existingItem.getTripId(),
        existingItem.getName(),
        existingItem.getQuantity(),
        inputData.isPacked()
    );

    try {
      packingGateway.save(updatedItem);

    } catch (RuntimeException e) {
      presenter.prepareFailView("Unable to update packing status.");
      return;
    }

    if (inputData.isPacked()) {
      presenter.prepareSuccessView("Item marked as packed!");
    } else {
      presenter.prepareSuccessView("Item marked as unpacked!");
    }
  }
}
