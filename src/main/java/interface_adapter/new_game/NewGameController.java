package interface_adapter.new_game;

import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.SwingWorker;

import use_case.new_game.NewGameInputBoundary;
import use_case.new_game.NewGameInputData;

/**
 * Turns the "New Game" button press into a call on the use case.
 */
public class NewGameController {

    private static final Logger LOGGER = Logger.getLogger(NewGameController.class.getName());

    private final NewGameInputBoundary newGameInteractor;

    public NewGameController(NewGameInputBoundary newGameInteractor) {
        this.newGameInteractor = newGameInteractor;
    }

    /** Starts a new game on the calling thread. */
    public void execute() {
        newGameInteractor.execute(new NewGameInputData());
    }

    /**
     * Starts a new game on a background thread, because fetching the
     * weather (Story 9) can take a few seconds and the window must not
     * freeze. The presenter must be safe to call from that thread (see
     * SwingThreadNewGamePresenter).
     *
     * @param whenDone runs on Swing's thread once the game has started or failed
     */
    public void executeInBackground(Runnable whenDone) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                // Not just execute(): inside a SwingWorker that would mean
                // SwingWorker.execute(), and the game would never start.
                NewGameController.this.execute();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    LOGGER.log(Level.WARNING, "Starting a new game failed", ex.getCause());
                }
                whenDone.run();
            }
        }.execute();
    }
}
