package use_case.packing_checklist;

import entity.PackingItem;
import entity.Trip;
import use_case.trip_management.TripGateway;

import java.util.UUID;

public class CreatePackingItemInteractor
        implements CreatePackingItemInputBoundary {

    private final PackingGateway packingGateway;
    private final TripGateway tripGateway;
    private final CreatePackingItemOutputBoundary presenter;

    public CreatePackingItemInteractor(
            PackingGateway packingGateway,
            TripGateway tripGateway,
            CreatePackingItemOutputBoundary presenter) {

        this.packingGateway = packingGateway;
        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(CreatePackingItemInputData inputData) {

        if (inputData == null
                || inputData.getUserId() == null
                || inputData.getUserId().trim().isEmpty()
                || inputData.getTripId() == null
                || inputData.getTripId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid trip or user information.");
            return;
        }

        final Trip trip;

        try {
            trip = tripGateway.findById(inputData.getTripId());
        } catch (RuntimeException e) {
            presenter.prepareFailView("Unable to load trip.");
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

        final PackingItem item;

        try {
            item = new PackingItem(
                    UUID.randomUUID().toString(),
                    trip.getTripId(),
                    inputData.getName(),
                    inputData.getQuantity(),
                    false
            );
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        try {
            packingGateway.save(item);
        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to save packing item.");
            return;
        }

        CreatePackingItemOutputData outputData =
                new CreatePackingItemOutputData(
                        item.getItemId(),
                        item.getTripId(),
                        item.getName(),
                        item.getQuantity()
                );

        presenter.prepareSuccessView(outputData);
    }
}
