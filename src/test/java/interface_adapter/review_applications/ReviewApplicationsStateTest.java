package interface_adapter.review_applications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.ApplicationStatus;

class ReviewApplicationsStateTest {

    private ReviewApplicationsState state;

    @BeforeEach
    void setUp() {
        state = new ReviewApplicationsState();
    }

    @Test
    void newStateIsEmpty() {
        assertEquals(0, state.getApplicationCount());
        assertEquals("", state.getMessage());
        assertEquals("", state.getDetailMessage());
        assertFalse(state.hasDetails());
    }

    @Test
    void addApplicationKeepsTheListsInStep() {
        state.addApplication("a1", "Mochi", "Alice", "2026-11-16", "PENDING");
        state.addApplication("a2", "Tofu", "Bob", "2026-11-17", "APPROVED");

        assertEquals(2, state.getApplicationCount());
        assertEquals(List.of("a1", "a2"), state.getApplicationIds());
        assertEquals(List.of("Mochi", "Tofu"), state.getPetNames());
        assertEquals(List.of("Alice", "Bob"), state.getAdopterNames());
        assertEquals(List.of("2026-11-16", "2026-11-17"), state.getSubmittedDates());
        assertEquals(List.of("PENDING", "APPROVED"), state.getStatuses());
    }

    @Test
    void clearApplicationsEmptiesEveryList() {
        state.addApplication("a1", "Mochi", "Alice", "2026-11-16", "PENDING");

        state.clearApplications();

        assertEquals(0, state.getApplicationCount());
        assertTrue(state.getPetNames().isEmpty());
        assertTrue(state.getAdopterNames().isEmpty());
        assertTrue(state.getSubmittedDates().isEmpty());
        assertTrue(state.getStatuses().isEmpty());
    }

    @Test
    void listsCannotBeChangedFromOutside() {
        state.addApplication("a1", "Mochi", "Alice", "2026-11-16", "PENDING");

        assertThrows(UnsupportedOperationException.class, () -> state.getApplicationIds().add("x"));
        assertThrows(UnsupportedOperationException.class, () -> state.getPetNames().clear());
        assertThrows(UnsupportedOperationException.class, () -> state.getAdopterNames().clear());
        assertThrows(UnsupportedOperationException.class, () -> state.getSubmittedDates().clear());
        assertThrows(UnsupportedOperationException.class, () -> state.getStatuses().clear());
    }

    @Test
    void messageCanBeSet() {
        state.setMessage("No applications yet.");

        assertEquals("No applications yet.", state.getMessage());
    }

    @Test
    void detailFieldsRoundTrip() {
        fillDetails();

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
        assertEquals("Opened", state.getDetailMessage());
    }

    @Test
    void clearDetailsEmptiesFieldsButKeepsTheMessage() {
        fillDetails();

        state.clearDetails();

        assertFalse(state.hasDetails());
        assertEquals("", state.getDetailApplicationId());
        assertEquals("", state.getDetailPetName());
        assertEquals("", state.getDetailAdopterName());
        assertEquals("", state.getDetailSubmittedAt());
        assertEquals("", state.getDetailStatus());
        assertEquals("", state.getDetailHousingType());
        assertEquals("", state.getDetailPetExperience());
        assertEquals("", state.getDetailHouseholdMembers());
        assertEquals("", state.getDetailContactInfo());
        assertEquals("", state.getDetailNote());
        assertEquals("", state.getDetailAdminNote());
        assertEquals("Opened", state.getDetailMessage());
    }

    @Test
    void viewModelStatusOptionsStartWithAllThenEveryStatus() {
        final List<String> options = ReviewApplicationsViewModel.STATUS_OPTIONS;

        assertEquals(ReviewApplicationsViewModel.ALL_STATUSES, options.get(0));
        assertEquals(ApplicationStatus.values().length + 1, options.size());
        for (ApplicationStatus status : ApplicationStatus.values()) {
            assertTrue(options.contains(status.name()));
        }
    }

    @Test
    void viewModelStateCanBeReplaced() {
        final ReviewApplicationsViewModel viewModel = new ReviewApplicationsViewModel();

        viewModel.setState(state);

        assertEquals(state, viewModel.getState());
    }

    private void fillDetails() {
        state.setDetailApplicationId("a1");
        state.setDetailPetName("Mochi");
        state.setDetailAdopterName("Alice");
        state.setDetailSubmittedAt("2026-11-16");
        state.setDetailStatus("INTERVIEW");
        state.setDetailHousingType("Apartment");
        state.setDetailPetExperience("Had a cat");
        state.setDetailHouseholdMembers("2 adults");
        state.setDetailContactInfo("alice@example.com");
        state.setDetailNote("Loves cats");
        state.setDetailAdminNote("Call on Friday");
        state.setDetailMessage("Opened");
    }
}
