package interface_adapter.review_applications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.ApplicationStatus;
import use_case.review_applications.ReviewApplicationsInputBoundary;
import use_case.review_applications.ReviewApplicationsInputData;

class ReviewApplicationsControllerTest {

    private RecordingInteractor interactor;
    private ReviewApplicationsController controller;

    @BeforeEach
    void setUp() {
        interactor = new RecordingInteractor();
        controller = new ReviewApplicationsController(interactor);
    }

    @Test
    void executePassesPetIdAndStatus() {
        controller.execute("p1", "INTERVIEW");

        assertEquals(1, interactor.executeCalls);
        assertEquals("p1", interactor.lastInput.getPetId());
        assertEquals(ApplicationStatus.INTERVIEW, interactor.lastInput.getStatus());
    }

    @Test
    void allStatusesMeansNoStatusFilter() {
        controller.execute("p1", ReviewApplicationsViewModel.ALL_STATUSES);

        assertNull(interactor.lastInput.getStatus());
    }

    @Test
    void nullStatusMeansNoStatusFilter() {
        controller.execute(null, null);

        assertNull(interactor.lastInput.getStatus());
        assertNull(interactor.lastInput.getPetId());
    }

    @Test
    void emptyStatusMeansNoStatusFilter() {
        controller.execute("", "");

        assertNull(interactor.lastInput.getStatus());
        assertEquals("", interactor.lastInput.getPetId());
    }

    @Test
    void everyStatusOptionIsAccepted() {
        for (String option : ReviewApplicationsViewModel.STATUS_OPTIONS) {
            controller.execute(null, option);
        }

        assertEquals(ReviewApplicationsViewModel.STATUS_OPTIONS.size(), interactor.executeCalls);
    }

    @Test
    void unknownStatusIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> controller.execute(null, "MAYBE"));
        assertEquals(0, interactor.executeCalls);
    }

    @Test
    void viewApplicationPassesTheId() {
        controller.viewApplication("a7");

        assertEquals("a7", interactor.viewedId);
    }

    @Test
    void switchToUpdateApplicationViewIsForwarded() {
        controller.switchToUpdateApplicationView();

        assertEquals(1, interactor.switchCalls);
    }

    private static final class RecordingInteractor implements ReviewApplicationsInputBoundary {
        private ReviewApplicationsInputData lastInput;
        private int executeCalls;
        private String viewedId;
        private int switchCalls;

        @Override
        public void execute(ReviewApplicationsInputData reviewApplicationsInputData) {
            lastInput = reviewApplicationsInputData;
            executeCalls++;
        }

        @Override
        public void viewApplication(String applicationId) {
            viewedId = applicationId;
        }

        @Override
        public void switchToUpdateApplicationView() {
            switchCalls++;
        }
    }
}
