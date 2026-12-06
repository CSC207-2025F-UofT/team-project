package app;

import data_access.FilePackingDataAccessObject;
import data_access.FileTripDataAccessObject;
import entity.Trip;
import interface_adapter.packing_checklist.*;
import use_case.packing_checklist.*;
import use_case.trip_management.TripGateway;
import view.PackingChecklistView;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.function.Supplier;

public class PackingChecklistDemo {

    private static final String DEMO_USER = "demo-user-001";
    private static final String DEMO_TRIP = "demo-trip-packing";

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            TripGateway tripGateway =
                    new FileTripDataAccessObject(
                            Path.of("data", "demo-trips.json"));

            PackingGateway packingGateway =
                    new FilePackingDataAccessObject(
                            Path.of("data", "demo-packing.json"));

            if (tripGateway.findById(DEMO_TRIP) == null) {
                tripGateway.save(new Trip(
                        DEMO_TRIP,
                        DEMO_USER,
                        "Tokyo",
                        LocalDate.of(2027, 1, 10),
                        LocalDate.of(2027, 1, 15)
                ));
            }

            Supplier<String> userIdSupplier =
                    () -> DEMO_USER;

            PackingChecklistViewModel viewModel =
                    new PackingChecklistViewModel();

            CreatePackingItemController createController =
                    new CreatePackingItemController(
                            new CreatePackingItemInteractor(
                                    packingGateway,
                                    tripGateway,
                                    new CreatePackingItemPresenter(
                                            viewModel)));

            GetPackingItemsController getController =
                    new GetPackingItemsController(
                            new GetPackingItemsInteractor(
                                    packingGateway,
                                    tripGateway,
                                    new GetPackingItemsPresenter(
                                            viewModel)));

            UpdatePackingItemController updateController =
                    new UpdatePackingItemController(
                            new UpdatePackingItemInteractor(
                                    packingGateway,
                                    tripGateway,
                                    new UpdatePackingItemPresenter(
                                            viewModel)));

            DeletePackingItemController deleteController =
                    new DeletePackingItemController(
                            new DeletePackingItemInteractor(
                                    packingGateway,
                                    tripGateway,
                                    new DeletePackingItemPresenter(
                                            viewModel)));

            PackingChecklistView view =
                    new PackingChecklistView(
                            createController,
                            getController,
                            updateController,
                            deleteController,
                            viewModel,
                            userIdSupplier,
                            DEMO_TRIP
                    );

            JFrame frame = new JFrame(
                    "Roamly - Packing Checklist Demo");

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);

            frame.setContentPane(view);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
