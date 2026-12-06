package app;

import data_access.FileTripDataAccessObject;
import interface_adapter.trip_management.*;
import use_case.trip_management.*;
import view.CreateTripView;
import view.MyTripsView;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.util.function.Supplier;

public class TripManagementDemo {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Both pages share the same persistent gateway.
            TripGateway gateway = new FileTripDataAccessObject(
                    Path.of("data", "trips.json")
            );

            // Demo identity only.
            // Replace with the actual login session later.
            Supplier<String> userIdSupplier =
                    () -> "demo-user-001";

            // Create Trip dependencies.
            CreateTripViewModel createViewModel =
                    new CreateTripViewModel();

            CreateTripOutputBoundary createPresenter =
                    new CreateTripPresenter(createViewModel);

            CreateTripInputBoundary createInteractor =
                    new CreateTripInteractor(
                            gateway, createPresenter);

            CreateTripController createController =
                    new CreateTripController(createInteractor);

            CreateTripView createView =
                    new CreateTripView(
                            createController,
                            createViewModel,
                            userIdSupplier
                    );

            // My Trips dependencies.
            GetTripsViewModel getViewModel =
                    new GetTripsViewModel();

            GetTripsOutputBoundary getPresenter =
                    new GetTripsPresenter(getViewModel);

            GetTripsInputBoundary getInteractor =
                    new GetTripsInteractor(
                            gateway, getPresenter);

            GetTripsController getController =
                    new GetTripsController(getInteractor);


            DeleteTripOutputBoundary deletePresenter =
                    new DeleteTripPresenter(getViewModel);

            DeleteTripInputBoundary deleteInteractor =
                    new DeleteTripInteractor(gateway, deletePresenter);

            DeleteTripController deleteController =
                    new DeleteTripController(deleteInteractor);

            UpdateTripOutputBoundary updatePresenter =
                    new UpdateTripPresenter(getViewModel);

            UpdateTripInputBoundary updateInteractor =
                    new UpdateTripInteractor(gateway, updatePresenter);

            UpdateTripController updateController =
                    new UpdateTripController(updateInteractor);


            MyTripsView myTripsView =
                    new MyTripsView(
                            getController,
                            deleteController,
                            updateController,
                            getViewModel,
                            userIdSupplier,
                            tripId -> {
                                JOptionPane.showMessageDialog(
                                        null,
                                        "Selected trip: " + tripId
                                                + "\nOpen the main Roamly app "
                                                + "to manage its packing checklist."
                                );
                            }
                    );



            // Tab navigation.
            JTabbedPane tabs = new JTabbedPane();

            tabs.addTab("Create Trip", createView);
            tabs.addTab("My Trips", myTripsView);

            tabs.addChangeListener(e -> {
                if (tabs.getSelectedComponent() == myTripsView) {
                    myTripsView.refreshTrips();
                }
            });

            JFrame frame = new JFrame(
                    "Roamly - Trip Management");

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);

            frame.setContentPane(tabs);
            frame.setSize(850, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
