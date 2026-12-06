package interface_adapter.submit_application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import use_case.submit_application.SubmitApplicationOutputData;

class SubmitApplicationPresenterTest {

    private SubmitApplicationViewModel viewModel;
    private SubmitApplicationPresenter presenter;
    private int notifications;

    @BeforeEach
    void setUp() {
        viewModel = new SubmitApplicationViewModel();
        viewModel.addListener(() -> notifications++);
        presenter = new SubmitApplicationPresenter(viewModel);
    }

    @Test
    void successShowsAConfirmationAndClearsTheOldError() {
        viewModel.getState().setError("Please enter your contact information.");

        presenter.prepareSuccessView(new SubmitApplicationOutputData("a1", "Mochi"));

        assertEquals("", viewModel.getState().getError());
        assertEquals("Your application for Mochi was submitted. You can follow it in My Applications.",
                viewModel.getState().getSuccessMessage());
        assertEquals(1, notifications);
    }

    @Test
    void failureShowsTheErrorAndClearsTheOldConfirmation() {
        viewModel.getState().setSuccessMessage("Your application for Mochi was submitted.");

        presenter.prepareFailView("This pet is no longer available.");

        assertEquals("This pet is no longer available.", viewModel.getState().getError());
        assertEquals("", viewModel.getState().getSuccessMessage());
        assertEquals(1, notifications);
    }
}
