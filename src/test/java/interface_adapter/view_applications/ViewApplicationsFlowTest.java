package interface_adapter.view_applications;

import entity.ApplicationStatus;
import org.junit.jupiter.api.Test;
import use_case.view_applications.AdminApplicationDetails;
import use_case.view_applications.ViewApplicationsDataAccessInterface;
import use_case.view_applications.ViewApplicationsInteractor;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewApplicationsFlowTest {

    // Creates sample application data for testing.
    private AdminApplicationDetails createSampleApplication() {
        return new AdminApplicationDetails(
                "A001", "P001", "testUser",
                "Jane", "Smith",
                "Test Address", "jane@example.com",
                "1234567890",
                "I would like to adopt this pet.",
                LocalDate.of(2026, 12, 1),
                ApplicationStatus.PENDING
        );
    }

    // Connects the components using a test DAO.
    private ViewApplicationsController createController(
            ViewApplicationsDataAccessInterface dao,
            ViewApplicationsViewModel viewModel) {

        return new ViewApplicationsController(
                new ViewApplicationsInteractor(
                        dao, new ViewApplicationsPresenter(viewModel)));
    }

    // Verifies that applications are successfully retrieved.
    @Test
    void testSuccessfulRetrieval() {
        AdminApplicationDetails application = createSampleApplication();
        ViewApplicationsViewModel viewModel = new ViewApplicationsViewModel();

        ViewApplicationsController controller =
                createController(() -> List.of(application), viewModel);

        controller.viewApplications();

        assertEquals(1, viewModel.getState().getApplications().size());
        assertEquals("A001", viewModel.getState()
                .getApplications().get(0).getApplicationID());
        assertNull(viewModel.getState().getError());
    }

    // Verifies that an empty application list is not an error.
    @Test
    void testEmptyApplications() {
        ViewApplicationsViewModel viewModel = new ViewApplicationsViewModel();

        ViewApplicationsController controller =
                createController(() -> List.of(), viewModel);

        controller.viewApplications();

        assertTrue(viewModel.getState().getApplications().isEmpty());
        assertNull(viewModel.getState().getError());
    }

    // Verifies that data access failures produce an error message.
    @Test
    void testRetrievalFailure() {
        ViewApplicationsViewModel viewModel = new ViewApplicationsViewModel();

        ViewApplicationsController controller =
                createController(() -> {
                    throw new IllegalStateException("Connection failed");
                }, viewModel);

        controller.viewApplications();

        assertTrue(viewModel.getState().getApplications().isEmpty());
        assertNotNull(viewModel.getState().getError());
    }
}