package interface_adapter.review_application;

import entity.ApplicationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.review_application.ReviewApplicationInteractor;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReviewApplicationFlowTest {

    private Map<String, ApplicationStatus> applications;
    private ReviewApplicationViewModel viewModel;
    private ReviewApplicationController controller;

    // Creates fresh test data before each test.
    @BeforeEach
    void setUp() {
        applications = new HashMap<>();
        applications.put("A001", ApplicationStatus.PENDING);
        applications.put("A002", ApplicationStatus.CANCELLED);

        viewModel = new ReviewApplicationViewModel();

        controller = new ReviewApplicationController(
                new ReviewApplicationInteractor(
                        (id, decision) -> applications.replace(
                                id, ApplicationStatus.PENDING, decision),
                        new ReviewApplicationPresenter(viewModel)
                )
        );
    }

    // Verifies successful approval.
    @Test
    void testApproveApplication() {
        controller.reviewApplication("A001", ApplicationStatus.APPROVED);

        assertEquals(ApplicationStatus.APPROVED, applications.get("A001"));
        assertEquals("A001", viewModel.getState().getApplicationID());
        assertEquals(ApplicationStatus.APPROVED, viewModel.getState().getStatus());
        assertNull(viewModel.getState().getError());
    }

    // Verifies successful rejection.
    @Test
    void testRejectApplication() {
        controller.reviewApplication("A001", ApplicationStatus.REJECTED);

        assertEquals(ApplicationStatus.REJECTED, applications.get("A001"));
        assertEquals(ApplicationStatus.REJECTED, viewModel.getState().getStatus());
        assertNull(viewModel.getState().getError());
    }

    // Verifies that an application cannot be reviewed twice.
    @Test
    void testRepeatedReview() {
        controller.reviewApplication("A001", ApplicationStatus.APPROVED);
        controller.reviewApplication("A001", ApplicationStatus.REJECTED);

        assertEquals(ApplicationStatus.APPROVED, applications.get("A001"));
        assertNotNull(viewModel.getState().getError());
        assertNull(viewModel.getState().getStatus());
    }

    // Verifies that cancelled applications cannot be reviewed.
    @Test
    void testCancelledApplication() {
        controller.reviewApplication("A002", ApplicationStatus.APPROVED);

        assertEquals(ApplicationStatus.CANCELLED, applications.get("A002"));
        assertNotNull(viewModel.getState().getError());
    }

    // Verifies that nonexistent applications cannot be reviewed.
    @Test
    void testApplicationNotFound() {
        controller.reviewApplication("A999", ApplicationStatus.APPROVED);

        assertFalse(applications.containsKey("A999"));
        assertNotNull(viewModel.getState().getError());
    }

    // Verifies that invalid review decisions are rejected.
    @Test
    void testInvalidDecision() {
        controller.reviewApplication("A001", ApplicationStatus.CANCELLED);

        assertEquals(ApplicationStatus.PENDING, applications.get("A001"));
        assertNotNull(viewModel.getState().getError());
    }

    // Verifies that data access failures are handled.
    @Test
    void testDataAccessFailure() {
        ReviewApplicationController failingController =
                new ReviewApplicationController(
                        new ReviewApplicationInteractor(
                                (id, decision) -> {
                                    throw new IllegalStateException("Connection failed");
                                },
                                new ReviewApplicationPresenter(viewModel)
                        )
                );

        failingController.reviewApplication("A001", ApplicationStatus.APPROVED);

        assertNotNull(viewModel.getState().getError());
        assertNull(viewModel.getState().getStatus());
    }
}