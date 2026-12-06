package app;

import data_access.FileActivityDataAccessObject;
import data_access.FileTripDataAccessObject;
import entity.Trip;
import interface_adapter.activity_scheduling.*;
import use_case.activity_scheduling.*;
import use_case.trip_management.TripGateway;
import view.ActivitySchedulingView;

import javax.swing.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.function.Supplier;

public class ActivitySchedulingDemo {

    private static final String DEMO_USER = "demo-user-001";
    private static final String DEMO_TRIP = "demo-trip-activity";

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Use separate demo files to protect real data.
            TripGateway tripGateway =
                    new FileTripDataAccessObject(
                            Path.of("data", "demo-activity-trips.json"));

            ActivityGateway activityGateway =
                    new FileActivityDataAccessObject(
                            Path.of("data", "demo-activities.json"));

            // Create one sample trip.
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

            ActivitySchedulingViewModel viewModel =
                    new ActivitySchedulingViewModel();

            // Create Activity
            CreateActivityController createController =
                    new CreateActivityController(
                            new CreateActivityInteractor(
                                    activityGateway,
                                    tripGateway,
                                    new CreateActivityPresenter(
                                            viewModel)));

            // Get Activities
            GetActivitiesController getController =
                    new GetActivitiesController(
                            new GetActivitiesInteractor(
                                    activityGateway,
                                    tripGateway,
                                    new GetActivitiesPresenter(
                                            viewModel)));

            // Update Activity
            UpdateActivityController updateController =
                    new UpdateActivityController(
                            new UpdateActivityInteractor(
                                    activityGateway,
                                    tripGateway,
                                    new UpdateActivityPresenter(
                                            viewModel)));

            // Delete Activity
            DeleteActivityController deleteController =
                    new DeleteActivityController(
                            new DeleteActivityInteractor(
                                    activityGateway,
                                    tripGateway,
                                    new DeleteActivityPresenter(
                                            viewModel)));

            ActivitySchedulingView view =
                    new ActivitySchedulingView(
                            createController,
                            getController,
                            updateController,
                            deleteController,
                            viewModel,
                            userIdSupplier,
                            DEMO_TRIP
                    );

            JFrame frame = new JFrame(
                    "Roamly - Activity Scheduling Demo");

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);

            frame.setContentPane(view);
            frame.setSize(950, 620);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
