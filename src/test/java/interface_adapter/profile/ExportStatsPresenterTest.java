package interface_adapter.profile;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import use_case.export_stats.ExportStatsOutputData;

/** Tests for ExportStatsPresenter: the popup message on the Profile screen. */
class ExportStatsPresenterTest {

    private final ProfileViewModel profileViewModel = new ProfileViewModel();
    private final ExportStatsPresenter presenter = new ExportStatsPresenter(profileViewModel);

    @Test
    void successSaysWhereTheImageWasSaved() {
        presenter.prepareSuccessView(new ExportStatsOutputData("/Users/arnab/Desktop/card.png"));

        assertEquals(
                "Saved your stats card to:\n/Users/arnab/Desktop/card.png",
                profileViewModel.getState().getMessage());
        assertNull(profileViewModel.getState().getError());
    }

    @Test
    void failShowsTheError() {
        presenter.prepareFailView("Couldn't save the image. Try a different folder.");

        assertEquals(
                "Couldn't save the image. Try a different folder.",
                profileViewModel.getState().getError());
        assertNull(profileViewModel.getState().getMessage());
    }
}
