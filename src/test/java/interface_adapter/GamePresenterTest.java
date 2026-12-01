package interface_adapter;

import org.junit.jupiter.api.Test;
import use_case.GameOutputAssembler;
import use_case.GameOutputData;

import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.*;

class GamePresenterTest {

    private Runnable pendingUpdate;

    @Test
    void testBusyState() {
        GameViewModel model = new GameViewModel();
        GameOutputData previous = model.getState().data();
        GameOutputData data = new GameOutputAssembler().fromNoGame("Test");

        // Save the update so the test can run it later.
        UiDispatcher dispatcher = update -> pendingUpdate = update;
        GamePresenter presenter = new GamePresenter(model, dispatcher);

        presenter.present(data);

        // The model should not change before the update runs.
        assertSame(previous, model.getState().data());
        assertNotNull(pendingUpdate);

        // The presenter must preserve the busy value at execution time.
        model.setBusy(true);
        pendingUpdate.run();

        assertSame(data, model.getState().data());
        assertTrue(model.getState().busy());
    }

    @Test
    void testSwingUpdate() throws Exception {
        GameViewModel model = new GameViewModel();
        GameOutputData data = new GameOutputAssembler().fromNoGame("Test");
        boolean[] updatedOnEdt = {false};

        model.addPropertyChangeListener(event ->
                updatedOnEdt[0] = SwingUtilities.isEventDispatchThread());

        GamePresenter presenter = new GamePresenter(
                model, new SwingUiDispatcher());

        presenter.present(data);

        // Wait until the previously queued view update has finished.
        SwingUtilities.invokeAndWait(() -> { });

        assertSame(data, model.getState().data());
        assertTrue(updatedOnEdt[0]);
    }
}
