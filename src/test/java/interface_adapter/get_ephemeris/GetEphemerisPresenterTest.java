
package interface_adapter.get_ephemeris;

import org.junit.jupiter.api.Test;
import use_case.get_ephemeris.GetEphemerisOutputData;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GetEphemerisPresenterTest {

    @Test
    void successUpdatesViewModel() {
        final GetEphemerisViewModel viewModel = new GetEphemerisViewModel();
        final GetEphemerisPresenter presenter = new GetEphemerisPresenter(viewModel);

        viewModel.getState().setEphemerisError("Previous error");

        final AtomicInteger notifications = new AtomicInteger();
        viewModel.addViewModelListener(notifications::incrementAndGet);

        final GetEphemerisOutputData outputData =
                new GetEphemerisOutputData(Collections.emptyList());

        presenter.prepareSuccessView(outputData);

        assertTrue(viewModel.getState().getEphemerisData().isEmpty());
        assertNull(viewModel.getState().getEphemerisError());
        assertEquals(1, notifications.get());
    }

    @Test
    void failureUpdatesViewModel() {
        final GetEphemerisViewModel viewModel = new GetEphemerisViewModel();
        final GetEphemerisPresenter presenter = new GetEphemerisPresenter(viewModel);

        // Simulate previously retrieved ephemeris data.
        viewModel.getState().setEphemerisData(Collections.singletonList(null));
        assertEquals(1, viewModel.getState().getEphemerisData().size());

        final AtomicInteger notifications = new AtomicInteger();
        viewModel.addViewModelListener(notifications::incrementAndGet);

        presenter.prepareFailView("Invalid coordinates");

        assertEquals("Invalid coordinates",
                viewModel.getState().getEphemerisError());
        assertTrue(viewModel.getState().getEphemerisData().isEmpty());
        assertEquals(1, notifications.get());
    }
}
