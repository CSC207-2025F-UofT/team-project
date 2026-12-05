package interface_adapter.add_stamp;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.stamp_dish.StampDishOutputData;

class StampDishPresenterTest {
    private AddStampViewModel viewModel;
    private StampDishPresenter presenter;
    private int notifications;

    @BeforeEach
    void setUp() {
        viewModel = new AddStampViewModel();
        viewModel.addListener(() -> notifications++);
        presenter = new StampDishPresenter(viewModel);
        notifications = 0;
    }

    @Test
    void newCountryShowsNewCountryMessage() {
        presenter.prepareSuccessView(new StampDishOutputData("Pad Thai", "Thailand", true, 1, 1));

        assertEquals("New country: Thailand!", viewModel.getState().getSuccessMessage());
        assertEquals("", viewModel.getState().getErrorMessage());
        assertEquals(1, notifications);
    }

    @Test
    void repeatCountryShowsStampedMessage() {
        presenter.prepareSuccessView(
                new StampDishOutputData("Pad See Ew", "Thailand", false, 2, 1));

        assertEquals("Stamped Pad See Ew.", viewModel.getState().getSuccessMessage());
    }

    @Test
    void successUpdatesSummaryAndClearsForm() {
        presenter.prepareSuccessView(new StampDishOutputData("Injera", "Ethiopia", true, 3, 2));

        assertEquals("Passport: 3 stamps · 2 countries", viewModel.getState().getPassportSummary());
        assertTrue(viewModel.getState().isClearForm());
    }

    @Test
    void failShowsErrorAndKeepsForm() {
        viewModel.getState().setSuccessMessage("New country: Thailand!");

        presenter.prepareFailView("Pick a country.");

        assertEquals("Pick a country.", viewModel.getState().getErrorMessage());
        assertEquals("", viewModel.getState().getSuccessMessage());
        assertFalse(viewModel.getState().isClearForm());
        assertEquals(1, notifications);
    }
}
