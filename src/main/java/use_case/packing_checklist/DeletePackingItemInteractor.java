package use_case.packing_checklist;

import entity.PackingItem;
import entity.Trip;
import use_case.trip_management.TripGateway;

public class DeletePackingItemInteractor
        implements DeletePackingItemInputBoundary {

    private final PackingGateway packingGateway;
    private final TripGateway tripGateway;
    private final DeletePackingItemOutputBoundary presenter;

    public DeletePackingItemInteractor(
            PackingGateway packingGateway,
            TripGateway tripGateway,
            DeletePackingItemOutputBoundary presenter) {

        this.packingGateway = packingGateway;
        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeletePackingItemInputData inputData) {

        if (inputData == null
                || inputData.getUserId() == null
                || inputData.getUserId().trim().isEmpty()
                || inputData.getItemId() == null
                || inputData.getItemId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid item or user information.");
            return;
        }

        final PackingItem item;
        final Trip trip;

        try {
            item = packingGateway.findById(
                    inputData.getItemId());

            if (item == null) {
                presenter.prepareFailView("Packing item not found.");
                return;
            }

            trip = tripGateway.findById(item.getTripId());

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

        try {
            packingGateway.delete(item.getItemId());

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to delete packing item.");
            return;
        }

        presenter.prepareSuccessView(
                "Packing item deleted successfully!");
    }
}
