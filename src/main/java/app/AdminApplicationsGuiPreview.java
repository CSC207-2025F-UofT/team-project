package app;

import entity.ApplicationStatus;
import frameworks.view.AdminApplicationsView;
import interface_adapter.view_applications.*;
import interface_adapter.review_application.*;
import use_case.view_applications.AdminApplicationDetails;
import use_case.view_applications.ViewApplicationsInteractor;
import use_case.review_application.ReviewApplicationInteractor;
import javax.swing.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests the admin applications GUI using local sample data.
 */
public class AdminApplicationsGuiPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // Creates sample applications for GUI testing.
            Map<String, AdminApplicationDetails> applications =
                    new LinkedHashMap<>();

            applications.put("A001", createApplication(
                    "A001", "P001", "Jane", "Smith",
                    ApplicationStatus.PENDING));

            applications.put("A002", createApplication(
                    "A002", "P003", "Alex", "Brown",
                    ApplicationStatus.APPROVED));

            applications.put("A003", createApplication(
                    "A003", "P005", "Emily", "Wilson",
                    ApplicationStatus.PENDING));

            applications.put("A004", createApplication(
                    "A004", "P002", "Taylor", "Lee",
                    ApplicationStatus.CANCELLED));

            // Connects the View Applications use case.
            ViewApplicationsViewModel viewModel =
                    new ViewApplicationsViewModel();

            ViewApplicationsController viewController =
                    new ViewApplicationsController(
                            new ViewApplicationsInteractor(
                                    () -> List.copyOf(applications.values()),
                                    new ViewApplicationsPresenter(viewModel)
                            )
                    );

            // Connects the Review Application use case.
            ReviewApplicationViewModel reviewViewModel =
                    new ReviewApplicationViewModel();

            ReviewApplicationController reviewController =
                    new ReviewApplicationController(
                            new ReviewApplicationInteractor(
                                    (id, decision) -> {
                                        AdminApplicationDetails application =
                                                applications.get(id);

                                        if (application == null
                                                || application.getStatus()
                                                != ApplicationStatus.PENDING) {
                                            return false;
                                        }

                                        applications.put(id,
                                                withStatus(application, decision));
                                        return true;
                                    },
                                    new ReviewApplicationPresenter(reviewViewModel)
                            )
                    );

            AdminApplicationsView view = new AdminApplicationsView(
                    viewController,
                    viewModel,
                    reviewController,
                    reviewViewModel
            );

            JFrame frame = new JFrame("Admin Applications GUI Testing");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setSize(900, 700);
            frame.setLocationRelativeTo(null);
            frame.add(view);
            frame.setVisible(true);

            view.refreshApplications();
        });
    }

    // Creates a sample application with fictional applicant information.
    private static AdminApplicationDetails createApplication(
            String id, String petID, String firstName,
            String lastName, ApplicationStatus status) {

        return new AdminApplicationDetails(
                id, petID, firstName.toLowerCase(),
                firstName, lastName,
                "123 Test Street",
                firstName.toLowerCase() + "@example.com",
                "1234567890",
                "I would love to provide a caring home for this pet.",
                LocalDate.of(2026, 12, 1),
                status
        );
    }

    // Creates a copy with an updated application status.
    private static AdminApplicationDetails withStatus(
            AdminApplicationDetails application,
            ApplicationStatus status) {

        return new AdminApplicationDetails(
                application.getApplicationID(),
                application.getPetID(),
                application.getAdopterUsername(),
                application.getFirstName(),
                application.getLastName(),
                application.getAddress(),
                application.getEmail(),
                application.getPhone(),
                application.getReason(),
                application.getDate(),
                status
        );
    }
}