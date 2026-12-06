package interface_adapter.update_application_status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.ApplicationStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.review_applications.ReviewApplicationsViewModel;
import use_case.update_application_status.UpdateApplicationInputBoundary;
import use_case.update_application_status.UpdateApplicationInputData;
import use_case.update_application_status.UpdateApplicationOutputData;

class UpdateApplicationAdapterTest {

    private UpdateApplicationViewModel viewModel;
    private ViewManagerModel viewManagerModel;
    private UpdateApplicationPresenter presenter;
    private RecordingInteractor interactor;
    private UpdateApplicationController controller;
    private int notifications;

    @BeforeEach
    void setUp() {
        viewModel = new UpdateApplicationViewModel();
        viewModel.addListener(() -> notifications++);
        viewManagerModel = new ViewManagerModel();
        presenter = new UpdateApplicationPresenter(viewModel, viewManagerModel, new ReviewApplicationsViewModel());
        interactor = new RecordingInteractor();
        controller = new UpdateApplicationController(interactor);
    }

    // ---------- Controller ----------

    @Test
    void controllerPassesIdStatusAndNote() {
        controller.execute("a1", "APPROVED", "Welcome home");

        assertEquals("a1", interactor.lastInput.getApplicationId());
        assertEquals(ApplicationStatus.APPROVED, interactor.lastInput.getNewStatus());
        assertEquals("Welcome home", interactor.lastInput.getAdminNote());
    }

    @Test
    void everyStatusNameIsAccepted() {
        for (ApplicationStatus status : ApplicationStatus.values()) {
            controller.execute("a1", status.name(), "");

            assertEquals(status, interactor.lastInput.getNewStatus());
        }
    }

    @Test
    void nullStatusIsPassedAsNoStatus() {
        controller.execute("a1", null, "note");

        assertNull(interactor.lastInput.getNewStatus());
    }

    @Test
    void emptyStatusIsPassedAsNoStatus() {
        controller.execute("a1", "", "note");

        assertNull(interactor.lastInput.getNewStatus());
    }

    @Test
    void unknownStatusIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> controller.execute("a1", "MAYBE", ""));
        assertNull(interactor.lastInput);
    }

    @Test
    void controllerForwardsSwitchToReview() {
        controller.switchToReviewApplicationView();

        assertEquals(1, interactor.switchCalls);
    }

    // ---------- Presenter ----------

    @Test
    void successSavesTheResultClearsTheErrorAndGoesBackToReview() {
        viewModel.getState().setUpdateError("old error");

        presenter.prepareSuccessView(new UpdateApplicationOutputData("a1", ApplicationStatus.INTERVIEW,
                "Call on Friday"));

        final UpdateApplicationState state = viewModel.getState();
        assertEquals("", state.getUpdateError());
        assertEquals(ApplicationStatus.INTERVIEW, state.getNewStatus());
        assertEquals("Call on Friday", state.getAdminNote());
        assertEquals(1, notifications);
        assertEquals(ReviewApplicationsViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }

    @Test
    void failShowsTheErrorAndStaysOnThisView() {
        viewManagerModel.setActiveView(UpdateApplicationViewModel.VIEW_NAME);

        presenter.prepareFailView("Please choose a status.");

        assertEquals("Please choose a status.", viewModel.getState().getUpdateError());
        assertEquals(1, notifications);
        assertEquals(UpdateApplicationViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }

    @Test
    void switchToReviewChangesTheActiveView() {
        presenter.switchToReviewApplicationView();

        assertEquals(ReviewApplicationsViewModel.VIEW_NAME, viewManagerModel.getActiveView());
        assertEquals(0, notifications);
    }

    // ---------- State and View Model ----------

    @Test
    void newStateIsEmpty() {
        final UpdateApplicationState state = new UpdateApplicationState();

        assertNull(state.getNewStatus());
        assertEquals("", state.getAdminNote());
        assertEquals("", state.getApplicationId());
        assertEquals("", state.getPetName());
        assertEquals("", state.getAdopterName());
        assertEquals("", state.getUpdateError());
    }

    @Test
    void stateFieldsRoundTrip() {
        final UpdateApplicationState state = new UpdateApplicationState();
        state.setNewStatus(ApplicationStatus.REJECTED);
        state.setAdminNote("Not a fit");
        state.setApplicationId("a1");
        state.setPetName("Mochi");
        state.setAdopterName("Alice");
        state.setUpdateError("error");

        assertEquals(ApplicationStatus.REJECTED, state.getNewStatus());
        assertEquals("Not a fit", state.getAdminNote());
        assertEquals("a1", state.getApplicationId());
        assertEquals("Mochi", state.getPetName());
        assertEquals("Alice", state.getAdopterName());
        assertEquals("error", state.getUpdateError());
    }

    @Test
    void viewModelStateCanBeReplaced() {
        final UpdateApplicationState state = new UpdateApplicationState();

        viewModel.setState(state);

        assertSame(state, viewModel.getState());
    }

    @Test
    void notifyReachesEveryListener() {
        final int[] second = new int[1];
        viewModel.addListener(() -> second[0]++);

        viewModel.notifyStateChanged();

        assertEquals(1, notifications);
        assertEquals(1, second[0]);
    }

    private static final class RecordingInteractor implements UpdateApplicationInputBoundary {
        private UpdateApplicationInputData lastInput;
        private int switchCalls;

        @Override
        public void execute(UpdateApplicationInputData inputData) {
            lastInput = inputData;
        }

        @Override
        public void switchToReviewApplicationView() {
            switchCalls++;
        }
    }
}
