package interface_adapter.spellcheck;

import org.junit.jupiter.api.Test;
import use_case.spellcheck.SpellcheckInputBoundary;
import use_case.spellcheck.SpellcheckInputData;
import use_case.spellcheck.SpellcheckOutputData;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpellcheckInterfaceAdapterTest {

    @Test
    void controllerForwardsTextToInteractor() {
        final String[] capturedText = new String[1];
        SpellcheckInputBoundary fakeInteractor = new SpellcheckInputBoundary() {
            @Override
            public void execute(SpellcheckInputData inputData) {
                capturedText[0] = inputData.getText();
            }
        };

        SpellcheckController controller = new SpellcheckController(fakeInteractor);
        controller.execute("Sample text");

        assertEquals("Sample text", capturedText[0]);
    }

    @Test
    void presenterSuccessUpdatesStateClearsErrorAndNotifiesListener() {
        SpellcheckViewModel viewModel = new SpellcheckViewModel();
        AtomicBoolean notified = new AtomicBoolean(false);
        viewModel.addListener(() -> notified.set(true));

        SpellcheckPresenter presenter = new SpellcheckPresenter(viewModel);
        presenter.prepareFailView("Old error");
        notified.set(false);

        presenter.prepareSuccessView(new SpellcheckOutputData(Arrays.asList("teh -> the")));

        assertTrue(notified.get());
        assertNull(viewModel.getState().getErrorMessage());
        assertEquals(Collections.singletonList("teh -> the"),
                viewModel.getState().getSuggestions());
    }

    @Test
    void presenterFailSetsErrorAndNotifiesListener() {
        SpellcheckViewModel viewModel = new SpellcheckViewModel();
        AtomicBoolean notified = new AtomicBoolean(false);
        viewModel.addListener(() -> notified.set(true));

        SpellcheckPresenter presenter = new SpellcheckPresenter(viewModel);
        presenter.prepareFailView("Text cannot be empty.");

        assertTrue(notified.get());
        assertEquals("Text cannot be empty.", viewModel.getState().getErrorMessage());
    }
}