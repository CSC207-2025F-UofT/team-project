package app;

import data_access.InMemoryTripDataAccessObject;
import interface_adapter.trip_management.CreateTripController;
import interface_adapter.trip_management.CreateTripPresenter;
import interface_adapter.trip_management.CreateTripViewModel;
import use_case.trip_management.CreateTripInputBoundary;
import use_case.trip_management.CreateTripInteractor;
import use_case.trip_management.CreateTripOutputBoundary;
import use_case.trip_management.TripGateway;
import view.CreateTripView;

import javax.swing.*;

public class CreateTripDemo {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            TripGateway gateway =
                    new InMemoryTripDataAccessObject();

            CreateTripViewModel viewModel =
                    new CreateTripViewModel();

            CreateTripOutputBoundary presenter =
                    new CreateTripPresenter(viewModel);

            CreateTripInputBoundary interactor =
                    new CreateTripInteractor(gateway, presenter);

            CreateTripController controller =
                    new CreateTripController(interactor);

            // Demo user ID; actual app uses logged-in user.
            CreateTripView view =
                    new CreateTripView(
                            controller,
                            viewModel,
                            () -> "demo-user-001"
                    );

            JFrame frame = new JFrame("Roamly - Create Trip");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.setSize(750, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
