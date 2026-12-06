package use_case.packing_checklist;

import entity.PackingItem;
import entity.Trip;
import use_case.trip_management.TripGateway;

public class UpdatePackingItemInteractor
        implements UpdatePackingItemInputBoundary {

    private final PackingGateway packingGateway;
    private final TripGateway tripGateway;
    private final UpdatePackingItemOutputBoundary presenter;

    public UpdatePackingItemInteractor(
            PackingGateway packingGateway,
            TripGateway tripGateway,
            UpdatePackingItemOutputBoundary presenter) {

        this.packingGateway = packingGateway;
        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(UpdatePackingItemInputData inputData) {

        if (inputData == null
                || inputData.getUserId() == null
                || inputData.getUserId().trim().isEmpty()
                || inputData.getItemId() == null
                || inputData.getItemId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid item or user information.");
            return;
        }

        final PackingItem existingItem;
        final Trip trip;

        try {
            existingItem = packingGateway.findById(
                    inputData.getItemId());

            if (existingItem == null) {
                presenter.prepareFailView("Packing item not found.");
                return;
            }

            trip = tripGateway.findById(
                    existingItem.getTripId());

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load packing item.");
            return;
        }

        if (trip == null) {
            presenter.prepareFailView("Trip not found.");
            return;
        }

        if (!trip.getUserId().equals(inputData.getUserId())) {
            presenter.prepareFailView(
                    "You cannot modify another user's trip.");
            return;
        }

        final PackingItem updatedItem;

        try {
            updatedItem = new PackingItem(
                    existingItem.getItemId(),
                    existingItem.getTripId(),
                    inputData.getName(),
                    inputData.getQuantity(),
                    existingItem.isPacked()
            );

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        try {
            packingGateway.save(updatedItem);

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to update packing item.");
            return;
        }

        presenter.prepareSuccessView(
                "Packing item updated successfully!");
    }
}
