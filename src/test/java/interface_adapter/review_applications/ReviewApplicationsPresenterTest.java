package interface_adapter.review_applications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import interface_adapter.ViewManagerModel;
import interface_adapter.update_application_status.UpdateApplicationState;
import interface_adapter.update_application_status.UpdateApplicationViewModel;
import use_case.review_applications.ApplicationDetailsOutputData;
import use_case.review_applications.ReviewApplicationsOutputData;

class ReviewApplicationsPresenterTest {

    private ReviewApplicationsViewModel viewModel;
    private UpdateApplicationViewModel updateViewModel;
    private ViewManagerModel viewManagerModel;
    private ReviewApplicationsPresenter presenter;
    private int notifications;
    private int updateNotifications;

    @BeforeEach
    void setUp() {
        viewModel = new ReviewApplicationsViewModel();
        viewModel.addListener(() -> notifications++);
        updateViewModel = new UpdateApplicationViewModel();
        updateViewModel.addListener(() -> updateNotifications++);
        viewManagerModel = new ViewManagerModel();
        presenter = new ReviewApplicationsPresenter(viewModel, updateViewModel, viewManagerModel);
    }

    @Test
    void successFillsTheListAndClosesTheOpenedApplication() {
        final ReviewApplicationsState state = viewModel.getState();
        state.addApplication("old", "Old", "Old", "2020-01-01", "PENDING");
        state.setDetailApplicationId("old");
        state.setDetailMessage("stale");

        presenter.prepareSuccessView(new ReviewApplicationsOutputData(
                List.of("a1", "a2"), List.of("Mochi", "Tofu"), List.of("Alice", "Bob"),
                List.of(LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 17)),
                List.of("PENDING", "APPROVED")));

        assertEquals(List.of("a1", "a2"), state.getApplicationIds());
        assertEquals(List.of("Mochi", "Tofu"), state.getPetNames());
        assertEquals(List.of("Alice", "Bob"), state.getAdopterNames());
        assertEquals(List.of("2026-11-16", "2026-11-17"), state.getSubmittedDates());
        assertEquals(List.of("PENDING", "APPROVED"), state.getStatuses());
        assertEquals("Select an application to read the adopter's answers.", state.getMessage());
        assertFalse(state.hasDetails());
        assertEquals("", state.getDetailMessage());
        assertEquals(1, notifications);
    }

    @Test
    void failEmptiesTheListAndShowsTheError() {
        final ReviewApplicationsState state = viewModel.getState();
        state.addApplication("a1", "Mochi", "Alice", "2026-11-16", "PENDING");
        state.setDetailApplicationId("a1");
        state.setDetailMessage("stale");

        presenter.prepareFailView("No applications match.");

        assertEquals(0, state.getApplicationCount());
        assertEquals("No applications match.", state.getMessage());
        assertFalse(state.hasDetails());
        assertEquals("", state.getDetailMessage());
        assertEquals(1, notifications);
    }

    @Test
    void detailViewFillsEveryField() {
        viewModel.getState().setDetailMessage("old error");

        presenter.prepareDetailView(details("Loves cats", "Call on Friday"));

        final ReviewApplicationsState state = viewModel.getState();
        assertTrue(state.hasDetails());
        assertEquals("a1", state.getDetailApplicationId());
        assertEquals("Mochi", state.getDetailPetName());
        assertEquals("Alice", state.getDetailAdopterName());
        assertEquals("2026-11-16", state.getDetailSubmittedAt());
        assertEquals("INTERVIEW", state.getDetailStatus());
        assertEquals("Apartment", state.getDetailHousingType());
        assertEquals("Had a cat", state.getDetailPetExperience());
        assertEquals("2 adults", state.getDetailHouseholdMembers());
        assertEquals("alice@example.com", state.getDetailContactInfo());
        assertEquals("Loves cats", state.getDetailNote());
        assertEquals("Call on Friday", state.getDetailAdminNote());
        assertEquals("", state.getDetailMessage());
        assertEquals(1, notifications);
    }

    @Test
    void missingNotesShowPlaceholders() {
        presenter.prepareDetailView(details(null, ""));

        assertEquals("(no note from the adopter)", viewModel.getState().getDetailNote());
        assertEquals("(no note from the shelter yet)", viewModel.getState().getDetailAdminNote());
    }

    @Test
    void emptyAdopterNoteAndNullAdminNoteShowPlaceholders() {
        presenter.prepareDetailView(details("", null));

        assertEquals("(no note from the adopter)", viewModel.getState().getDetailNote());
        assertEquals("(no note from the shelter yet)", viewModel.getState().getDetailAdminNote());
    }

    @Test
    void detailFailClosesTheApplicationAndKeepsTheList() {
        final ReviewApplicationsState state = viewModel.getState();
        state.addApplication("a1", "Mochi", "Alice", "2026-11-16", "PENDING");
        state.setDetailApplicationId("a1");

        presenter.prepareDetailFailView("Application not found.");

        assertFalse(state.hasDetails());
        assertEquals("Application not found.", state.getDetailMessage());
        assertEquals(1, state.getApplicationCount());
        assertEquals(1, notifications);
    }

    @Test
    void switchToUpdateViewCopiesTheOpenedApplication() {
        presenter.prepareDetailView(details("Loves cats", "Call on Friday"));
        updateViewModel.getState().setUpdateError("old error");

        presenter.switchToUpdateApplicationView();

        final UpdateApplicationState updateState = updateViewModel.getState();
        assertEquals("a1", updateState.getApplicationId());
        assertEquals("Alice", updateState.getAdopterName());
        assertEquals("Mochi", updateState.getPetName());
        assertEquals("Call on Friday", updateState.getAdminNote());
        assertEquals("", updateState.getUpdateError());
        assertEquals(1, updateNotifications);
        assertEquals(UpdateApplicationViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }

    private static ApplicationDetailsOutputData details(String note, String adminNote) {
        return new ApplicationDetailsOutputData("a1", "p1", "Mochi", "Alice", LocalDate.of(2026, 11, 16),
                "INTERVIEW", "Apartment", "Had a cat", "2 adults", "alice@example.com", note, adminNote);
    }
}
