package interface_adapter.withdraw_application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import interface_adapter.track_applications.ApplicationRow;
import interface_adapter.track_applications.TrackApplicationsViewModel;
import use_case.withdraw_application.WithdrawApplicationOutputData;

class WithdrawApplicationPresenterTest {

    private TrackApplicationsViewModel viewModel;
    private WithdrawApplicationPresenter presenter;
    private int notifications;

    @BeforeEach
    void setUp() {
        viewModel = new TrackApplicationsViewModel();
        viewModel.addListener(() -> notifications++);
        final List<ApplicationRow> rows = new ArrayList<>();
        rows.add(new ApplicationRow("a1", "Mochi", "2026-11-16", "PENDING", "(no note from the shelter yet)"));
        rows.add(new ApplicationRow("a2", "Tofu", "2026-11-17", "INTERVIEW", "Call us on Friday"));
        viewModel.getState().setRows(rows);
        presenter = new WithdrawApplicationPresenter(viewModel);
    }

    @Test
    void successShowsTheNewStatusAndKeepsTheOtherRows() {
        presenter.prepareSuccessView(new WithdrawApplicationOutputData("a1", "WITHDRAWN"));

        final List<ApplicationRow> rows = viewModel.getState().getRows();
        assertEquals("WITHDRAWN", rows.get(0).getStatus());
        assertEquals("a1", rows.get(0).getApplicationId());
        assertEquals("Mochi", rows.get(0).getPetName());
        assertEquals("INTERVIEW", rows.get(1).getStatus());
        assertEquals("Your application for Mochi was withdrawn.", viewModel.getState().getMessage());
        assertEquals(1, notifications);
    }

    @Test
    void successForARowThatIsNotShownStillGivesAMessage() {
        presenter.prepareSuccessView(new WithdrawApplicationOutputData("other", "WITHDRAWN"));

        assertEquals("Your application for this pet was withdrawn.", viewModel.getState().getMessage());
        assertEquals("PENDING", viewModel.getState().getRows().get(0).getStatus());
    }

    @Test
    void failureShowsTheMessageAndKeepsTheList() {
        presenter.prepareFailView("Only a pending application can be withdrawn.");

        assertEquals("Only a pending application can be withdrawn.", viewModel.getState().getMessage());
        assertEquals(2, viewModel.getState().getRows().size());
        assertEquals(1, notifications);
    }
}
