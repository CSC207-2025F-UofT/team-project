package interface_adapter.profile;

import org.junit.jupiter.api.Test;
import use_case.delete_stamp.DeleteStampOutputData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DeleteStampPresenter: it confirms the deletion and asks the Profile to reload.
 */
class DeleteStampPresenterTest {

    private final ProfileViewModel profileViewModel = new ProfileViewModel();
    private final DeleteStampPresenter presenter = new DeleteStampPresenter(profileViewModel);

    @Test
    void successConfirmsTheDishAndAsksForAReload() {
        presenter.prepareSuccessView(new DeleteStampOutputData("arnab", "Ramen"));

        assertEquals("Deleted your Ramen stamp.", profileViewModel.getState().getMessage());
        assertTrue(profileViewModel.getState().isRefreshNeeded());
        assertNull(profileViewModel.getState().getError());
    }

    @Test
    void failureShowsTheErrorAndStillReloads() {
        presenter.prepareFailView("That stamp no longer exists.");

        assertEquals("That stamp no longer exists.", profileViewModel.getState().getError());
        assertTrue(profileViewModel.getState().isRefreshNeeded());
    }

    @Test
    void listenersAreToldAboutTheChange() {
        final int[] calls = {0};
        profileViewModel.addListener(() -> calls[0]++);

        presenter.prepareSuccessView(new DeleteStampOutputData("arnab", "Ramen"));

        assertEquals(1, calls[0]);
    }
}